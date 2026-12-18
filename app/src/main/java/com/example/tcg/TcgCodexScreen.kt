package com.example.tcg

import android.annotation.SuppressLint
import android.webkit.WebView
import android.webkit.WebViewClient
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
import androidx.compose.material.icons.rounded.Bolt
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.CollectionsBookmark
import androidx.compose.material.icons.rounded.ContentCopy
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.Shuffle
import androidx.compose.material.icons.rounded.SportsKabaddi
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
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
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import com.example.R
import com.example.game.BreathingSuit
import com.example.game.StoryCodex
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

private enum class CodexStage {
    GALLERY,
    CLASH,
    POWER_THROW
}

@Composable
fun TcgCodexScreen(
    onBackToDojo: () -> Unit
) {
    var selectedFilter by remember { mutableStateOf(CodexFilter.ALL) }
    var searchQuery by remember { mutableStateOf("") }
    var inspectedCard by remember { mutableStateOf<TcgCard?>(null) }
    var activeStage by remember { mutableStateOf(CodexStage.GALLERY) }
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
            activeStage != CodexStage.GALLERY -> activeStage = CodexStage.GALLERY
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
                                if (activeStage != CodexStage.GALLERY) activeStage = CodexStage.GALLERY else onBackToDojo()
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
                                text = when (activeStage) {
                                    CodexStage.GALLERY -> stringResource(R.string.title_codex).uppercase()
                                    CodexStage.CLASH -> "TCG CLASH ARENA"
                                    CodexStage.POWER_THROW -> "POWER CARD THROW"
                                },
                                style = MaterialTheme.typography.titleLarge,
                                color = NichirinGold,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Text(
                                text = when (activeStage) {
                                    CodexStage.GALLERY -> stringResource(R.string.subtitle_codex)
                                    CodexStage.CLASH -> "3:4 Collectible Card Duel"
                                    CodexStage.POWER_THROW -> "14 Breathing Style Canvas FX"
                                },
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }

                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        OutlinedButton(
                            onClick = {
                                activeStage = if (activeStage == CodexStage.CLASH) CodexStage.GALLERY else CodexStage.CLASH
                            },
                            modifier = Modifier
                                .heightIn(min = 48.dp)
                                .testTag("toggle_clash_mode_button"),
                            shape = RoundedCornerShape(12.dp),
                            contentPadding = PaddingValues(horizontal = 10.dp, vertical = 0.dp),
                            border = BorderStroke(
                                1.dp,
                                if (activeStage == CodexStage.CLASH) WaterPrimary else NichirinGold.copy(alpha = 0.7f)
                            ),
                            colors = ButtonDefaults.outlinedButtonColors(
                                contentColor = if (activeStage == CodexStage.CLASH) WaterPrimary else NichirinGold
                            )
                        ) {
                            Icon(
                                imageVector = if (activeStage == CodexStage.CLASH) Icons.Rounded.CollectionsBookmark else Icons.Rounded.SportsKabaddi,
                                contentDescription = null,
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(
                                text = if (activeStage == CodexStage.CLASH) "Gallery" else stringResource(R.string.action_clash_duel),
                                style = MaterialTheme.typography.labelSmall
                            )
                        }

                        OutlinedButton(
                            onClick = {
                                activeStage = if (activeStage == CodexStage.POWER_THROW) CodexStage.GALLERY else CodexStage.POWER_THROW
                            },
                            modifier = Modifier
                                .heightIn(min = 48.dp)
                                .testTag("toggle_power_throw_button"),
                            shape = RoundedCornerShape(12.dp),
                            contentPadding = PaddingValues(horizontal = 10.dp, vertical = 0.dp),
                            border = BorderStroke(
                                1.dp,
                                if (activeStage == CodexStage.POWER_THROW) CrimsonBlade else NichirinGold.copy(alpha = 0.7f)
                            ),
                            colors = ButtonDefaults.outlinedButtonColors(
                                contentColor = if (activeStage == CodexStage.POWER_THROW) CrimsonBlade else NichirinGold
                            )
                        ) {
                            Icon(
                                imageVector = if (activeStage == CodexStage.POWER_THROW) Icons.Rounded.CollectionsBookmark else Icons.Rounded.Bolt,
                                contentDescription = null,
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(
                                text = if (activeStage == CodexStage.POWER_THROW) "Gallery" else stringResource(R.string.action_power_throw),
                                style = MaterialTheme.typography.labelSmall
                            )
                        }
                    }
                }
            }

            when (activeStage) {
                CodexStage.CLASH -> {
                    TcgClashArena(
                        onInspectCard = { inspectedCard = it },
                        modifier = Modifier.weight(1f)
                    )
                }
                CodexStage.POWER_THROW -> {
                    PowerThrowStageView(modifier = Modifier.weight(1f))
                }
                CodexStage.GALLERY -> {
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

                StoryCodex.forCardId(card.id)?.let { story ->
                    Surface(
                        modifier = Modifier.fillMaxWidth(),
                        shape = MaterialTheme.shapes.medium,
                        color = LacquerSurfaceElevated,
                        border = BorderStroke(1.dp, NichirinGold.copy(alpha = 0.35f))
                    ) {
                        Column(
                            modifier = Modifier.padding(12.dp),
                            verticalArrangement = Arrangement.spacedBy(5.dp)
                        ) {
                            Text(
                                text = "Story on Play",
                                style = MaterialTheme.typography.labelMedium,
                                color = NichirinGold
                            )
                            Text(
                                text = story.storyMoment,
                                style = MaterialTheme.typography.bodySmall,
                                color = ParchmentText
                            )
                            Text(
                                text = "\"${story.tagline}\"",
                                style = MaterialTheme.typography.labelSmall,
                                fontStyle = FontStyle.Italic,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            Text(
                                text = story.synergyNote,
                                style = MaterialTheme.typography.labelSmall,
                                color = WaterPrimary
                            )
                        }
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
    var heroLp by remember { mutableStateOf(200) }
    var villainLp by remember { mutableStateOf(200) }
    var clashRound by remember { mutableStateOf(1) }
    var heroWins by remember { mutableStateOf(0) }
    var villainWins by remember { mutableStateOf(0) }
    var duelFinished by remember { mutableStateOf(false) }
    var clashSummary by remember {
        mutableStateOf("200 LP Duel: Higher SPD strikes first, ATK - DEF calculates damage, Sun/Poison stops Demon Regen, Dawn hits Round 10!")
    }

    val hero = heroes[heroIdx]
    val villain = villains[villainIdx]

    fun cardStyle(card: TcgCard): BreathingSuit? = when {
        card.id in listOf("tanjiro", "giyu", "urokodaki", "gyokko") -> BreathingSuit.WATER
        card.id in listOf("rengoku", "nezuko") -> BreathingSuit.FLAME
        card.id in listOf("zenitsu", "kaigaku", "tengen", "hantengu") -> BreathingSuit.THUNDER
        card.id in listOf("inosuke", "sanemi", "obanai", "mitsuri", "muichiro") -> BreathingSuit.BEAST
        else -> null
    }

    fun cardSpeed(card: TcgCard): Int = when (card.id) {
        "yoriichi" -> 98
        "zenitsu" -> 95
        "tengen", "kokushibo" -> 92
        "shinobu", "akaza", "muzan" -> 90
        "sanemi", "mitsuri", "obanai", "muichiro", "doma" -> 86
        "rengoku", "giyu", "gyomei", "kaigaku" -> 82
        "tanjiro", "kanao", "nezuko", "inosuke", "nakime" -> 76
        "genya", "hantengu", "daki_gyutaro", "gyokko" -> 70
        "tamayo", "yushiro", "urokodaki", "enmu" -> 62
        else -> 52
    }

    fun resetDuel(message: String = "Fresh 200 LP Duel started! Round 1 — tap Clash! to strike.") {
        heroLp = 200
        villainLp = 200
        clashRound = 1
        duelFinished = false
        clashSummary = message
    }

    fun resolveClash() {
        if (duelFinished) {
            resetDuel()
            return
        }

        // Dawn Breaks Rule (Round 10+)
        if (clashRound >= 10 && villain.id != "muzan") {
            villainLp = 0
            heroWins++
            duelFinished = true
            clashSummary = "ROUND $clashRound — DAWN BREAKS! Sunlight reduces ${villain.name} to ash — ${hero.name} wins the duel!"
            return
        }

        var effectiveHeroAtk = hero.atk
        var effectiveVillainDef = villain.def
        var effectiveVillainAtk = villain.atk
        var effectiveHeroDef = hero.def
        val notes = mutableListOf<String>()

        // Card-specific signature abilities
        when (hero.id) {
            "tanjiro" -> {
                effectiveHeroAtk += 35
                notes.add("Hinokami Kagura (+35 ATK & Sun burn)")
            }
            "yoriichi" -> {
                effectiveHeroAtk += 120
                notes.add("Sun Breathing Thirteenth Form (+120 ATK)")
            }
            "obanai" -> {
                effectiveVillainDef = (effectiveVillainDef - 45).coerceAtLeast(0)
                notes.add("Winding Serpent Slash pierces DEF")
            }
            "giyu" -> {
                effectiveVillainAtk = (effectiveVillainAtk - 40).coerceAtLeast(0)
                notes.add("Dead Calm deflects incoming fury (-40 Demon ATK)")
            }
            "inosuke" -> {
                effectiveHeroAtk += 25
                notes.add("Beast Breathing twin-fang rush (+25 ATK)")
            }
            "zenitsu" -> {
                effectiveHeroAtk += 25
                notes.add("Thunderclap and Flash (+25 ATK)")
            }
            "shinobu" -> {
                effectiveHeroAtk += 20
                notes.add("Wisteria Poison halts Demon Regen")
            }
            "kanao" -> {
                effectiveVillainAtk = (effectiveVillainAtk - 25).coerceAtLeast(0)
                notes.add("Vermilion Eye reads enemy strikes (-25 Demon ATK)")
            }
            "muichiro" -> {
                effectiveVillainAtk = (effectiveVillainAtk - 20).coerceAtLeast(0)
                notes.add("Obscuring Mist evades strikes (-20 Demon ATK)")
            }
            "mitsuri" -> {
                effectiveHeroAtk += 20
                notes.add("Love Whip Slash (+20 ATK)")
            }
            "nezuko" -> {
                effectiveHeroAtk += 25
                notes.add("Exploding Blood flames (+25 ATK)")
            }
            "tengen" -> {
                effectiveHeroAtk += 25
                notes.add("Musical Score explodes (+25 ATK)")
            }
            "genya" -> {
                effectiveHeroAtk += 20
                notes.add("Demon Consumption (+20 ATK)")
            }
            "sanemi" -> {
                effectiveHeroAtk += 30
                notes.add("Wind Gale (+30 ATK)")
            }
            "gyomei" -> {
                effectiveHeroDef += 25
                notes.add("Stone Guard (+25 DEF)")
            }
            "tamayo" -> {
                heroLp = (heroLp + 20).coerceAtMost(200)
                notes.add("Tamayo's Medicine heals +20 LP & stops Regen")
            }
            "kagaya" -> {
                effectiveHeroAtk += 20
                effectiveHeroDef += 20
                notes.add("Corps Blessing (+20 ATK/DEF)")
            }
        }

        // Rank & Breathing Type Advantage rules
        val isHashiraOrLegend = hero.rank.contains("Hashira", true) || hero.rank.contains("Legendary", true)
        val isUpperMoon = villain.rank.contains("Upper", true) || villain.id == "muzan"
        val isLowerOrBasic = villain.rank.contains("Lower", true) || villain.rank.equals("Basic", true)

        if (isHashiraOrLegend && isLowerOrBasic) {
            effectiveHeroAtk += 20
            notes.add("Hashira Rank (+20 ATK vs Lower/Basic)")
        }
        if (isUpperMoon && !isHashiraOrLegend) {
            effectiveVillainAtk += 25
            effectiveHeroAtk = (effectiveHeroAtk - 20).coerceAtLeast(0)
            notes.add("Upper Moon pressure (+25 ATK, -20 Hero ATK)")
        }

        val heroStyle = cardStyle(hero)
        val villainStyle = cardStyle(villain)
        var minHeroDamage = 10
        if (heroStyle != null && villainStyle != null) {
            val adv = StoryCodex.breathingAdvantageLabel(heroStyle, villainStyle)
            if (adv != null) {
                effectiveHeroAtk += 25
                minHeroDamage = 15
                notes.add("$adv (+25 ATK)")
            } else {
                val demonAdv = StoryCodex.breathingAdvantageLabel(villainStyle, heroStyle)
                if (demonAdv != null) {
                    effectiveVillainAtk += 25
                    notes.add("$demonAdv (+25 Demon ATK)")
                }
            }
        }
        if (hero.id == "tanjiro" || hero.id == "yoriichi") {
            effectiveHeroAtk += 30
        }

        if (villain.id == "kaigaku") {
            effectiveHeroDef = (effectiveHeroDef - 25).coerceAtLeast(0)
        } else if (villain.id == "akaza") {
            effectiveVillainAtk += 15
        } else if (villain.id == "kokushibo") {
            effectiveVillainAtk += 20
        } else if (villain.id == "nakime") {
            effectiveVillainDef += 15
        } else if (villain.id == "doma") {
            effectiveHeroAtk = (effectiveHeroAtk - 20).coerceAtLeast(0)
        } else if (villain.id == "muzan") {
            effectiveVillainAtk += 25
        }

        val isDuo = villain.id == "daki_gyutaro" || villain.id == "susamaru_yahaba"
        val heroDamage = (effectiveHeroAtk - effectiveVillainDef).coerceAtLeast(minHeroDamage)
        val villainDamage = if (isDuo) {
            val singleStrike = ((effectiveVillainAtk * 0.65f).toInt() - effectiveHeroDef).coerceAtLeast(8)
            notes.add("Duo Twin-Strike hit twice ($singleStrike x2)")
            singleStrike * 2
        } else {
            (effectiveVillainAtk - effectiveHeroDef).coerceAtLeast(10)
        }

        val heroSpd = cardSpeed(hero)
        val villainSpd = cardSpeed(villain)
        var nextHeroLp = heroLp
        var nextVillainLp = villainLp
        val firstStrikeLog: String

        if (heroSpd > villainSpd) {
            nextVillainLp = (nextVillainLp - heroDamage).coerceAtLeast(0)
            if (nextVillainLp == 0) {
                firstStrikeLog = "${hero.name} (SPD $heroSpd) struck first for $heroDamage dmg and defeated ${villain.name} before it could counter!"
            } else {
                nextHeroLp = (nextHeroLp - villainDamage).coerceAtLeast(0)
                firstStrikeLog = "${hero.name} (SPD $heroSpd) struck first ($heroDamage dmg); ${villain.name} countered ($villainDamage dmg)."
            }
        } else if (villainSpd > heroSpd) {
            nextHeroLp = (nextHeroLp - villainDamage).coerceAtLeast(0)
            if (nextHeroLp == 0) {
                firstStrikeLog = "${villain.name} (SPD $villainSpd) struck first for $villainDamage dmg and knocked out ${hero.name}!"
            } else {
                nextVillainLp = (nextVillainLp - heroDamage).coerceAtLeast(0)
                firstStrikeLog = "${villain.name} (SPD $villainSpd) struck first ($villainDamage dmg); ${hero.name} countered ($heroDamage dmg)."
            }
        } else {
            nextVillainLp = (nextVillainLp - heroDamage).coerceAtLeast(0)
            nextHeroLp = (nextHeroLp - villainDamage).coerceAtLeast(0)
            firstStrikeLog = "Tied SPD ($heroSpd): simultaneous blows ($heroDamage Hero dmg / $villainDamage Demon dmg)!"
        }

        // Demon Regeneration at End Step unless defeated or stopped by Sun/Poison
        val stoppedRegen = hero.id in listOf("tanjiro", "yoriichi", "shinobu", "tamayo")
        var regenText = ""
        if (nextVillainLp > 0 && nextHeroLp > 0) {
            if (!stoppedRegen) {
                val healAmt = if (isUpperMoon) 25 else 15
                nextVillainLp = (nextVillainLp + healAmt).coerceAtMost(200)
                regenText = " Demon Regen healed +$healAmt LP!"
            } else {
                regenText = " Sun/Wisteria Poison blocked Demon Regen!"
            }
        }

        heroLp = nextHeroLp
        villainLp = nextVillainLp

        if (nextVillainLp == 0) {
            heroWins++
            duelFinished = true
            val winTitle = if (villain.id == "muzan") "MUZAN SLAIN! Instant Corps Victory!" else "${hero.name} wins Round $clashRound!"
            clashSummary = "$winTitle $firstStrikeLog"
        } else if (nextHeroLp == 0) {
            villainWins++
            duelFinished = true
            clashSummary = "${villain.name} wins Round $clashRound! $firstStrikeLog"
        } else {
            clashRound++
            val detail = notes.firstOrNull()?.let { " [$it]" }.orEmpty()
            clashSummary = "Rd ${clashRound - 1}: $firstStrikeLog$regenText$detail"
        }
    }

    Column(
        modifier = modifier
            .fillMaxWidth()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        // 200 LP Scoreboard & Dawn Tracker
        Surface(
            modifier = Modifier
                .fillMaxWidth()
                .widthIn(max = 560.dp),
            shape = MaterialTheme.shapes.medium,
            color = LacquerSurface.copy(alpha = 0.88f),
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 14.dp, vertical = 10.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("Corps: $heroLp LP ($heroWins W)", style = MaterialTheme.typography.titleSmall, color = NichirinGold)
                    Text(
                        text = if (clashRound >= 10) "DAWN!" else "RD $clashRound / 10",
                        style = MaterialTheme.typography.labelLarge,
                        color = if (clashRound >= 8) NichirinGold else ParchmentText
                    )
                    Text("Demons: $villainLp LP ($villainWins W)", style = MaterialTheme.typography.titleSmall, color = CrimsonBlade)
                }
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    LinearProgressIndicator(
                        progress = { heroLp / 200f },
                        modifier = Modifier.weight(1f).height(7.dp),
                        color = NichirinGold,
                        trackColor = ObsidianBg,
                        strokeCap = StrokeCap.Round
                    )
                    LinearProgressIndicator(
                        progress = { villainLp / 200f },
                        modifier = Modifier.weight(1f).height(7.dp),
                        color = CrimsonBlade,
                        trackColor = ObsidianBg,
                        strokeCap = StrokeCap.Round
                    )
                }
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
                Text(
                    text = "SPD ${cardSpeed(hero)} • ${cardStyle(hero)?.displayName ?: hero.rank}",
                    style = MaterialTheme.typography.labelSmall,
                    color = WaterPrimary
                )
                OutlinedButton(
                    onClick = { heroIdx = (heroIdx + 1) % heroes.size },
                    modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp),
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
                Text(
                    text = "SPD ${cardSpeed(villain)} • ${villain.rank}",
                    style = MaterialTheme.typography.labelSmall,
                    color = CrimsonBlade
                )
                OutlinedButton(
                    onClick = { villainIdx = (villainIdx + 1) % villains.size },
                    modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp),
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

            OutlinedButton(
                onClick = { resetDuel() },
                modifier = Modifier
                    .height(48.dp)
                    .testTag("clash_reset_button"),
                shape = MaterialTheme.shapes.medium
            ) {
                Icon(Icons.Rounded.Refresh, contentDescription = "Reset 200 LP Duel", modifier = Modifier.size(18.dp))
            }

            Button(
                onClick = ::resolveClash,
                modifier = Modifier
                    .weight(1.2f)
                    .height(48.dp)
                    .testTag("clash_fight_button"),
                shape = MaterialTheme.shapes.medium,
                colors = ButtonDefaults.buttonColors(
                    containerColor = if (duelFinished) NichirinGold else CrimsonBlade,
                    contentColor = if (duelFinished) ObsidianBg else ParchmentText
                )
            ) {
                Icon(Icons.Rounded.AutoAwesome, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                    text = if (duelFinished) "New 200 LP Duel" else "Clash!",
                    fontWeight = FontWeight.ExtraBold
                )
            }
        }
    }
}

@SuppressLint("SetJavaScriptEnabled")
@Composable
private fun PowerThrowStageView(modifier: Modifier = Modifier) {
    var useDropInEngine by remember { mutableStateOf(true) }
    val targetUrl = if (useDropInEngine) {
        "file:///android_asset/breathing_vfx_engine.html"
    } else {
        "file:///android_asset/power_card_throw.html"
    }

    Column(modifier = modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .background(ObsidianBg.copy(alpha = 0.9f))
                .padding(horizontal = 12.dp, vertical = 6.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            FilterChip(
                selected = useDropInEngine,
                onClick = { useDropInEngine = true },
                label = { Text("VFX Engine (14 Styles)") },
                modifier = Modifier
                    .weight(1f)
                    .heightIn(min = 48.dp)
                    .testTag("vfx_engine_chip"),
                colors = FilterChipDefaults.filterChipColors(
                    selectedContainerColor = MaterialTheme.colorScheme.primaryContainer,
                    selectedLabelColor = NichirinGold,
                    containerColor = LacquerSurfaceElevated,
                    labelColor = MaterialTheme.colorScheme.onSurfaceVariant
                )
            )
            FilterChip(
                selected = !useDropInEngine,
                onClick = { useDropInEngine = false },
                label = { Text("Swipe Throw Deck") },
                modifier = Modifier
                    .weight(1f)
                    .heightIn(min = 48.dp)
                    .testTag("swipe_throw_chip"),
                colors = FilterChipDefaults.filterChipColors(
                    selectedContainerColor = MaterialTheme.colorScheme.primaryContainer,
                    selectedLabelColor = NichirinGold,
                    containerColor = LacquerSurfaceElevated,
                    labelColor = MaterialTheme.colorScheme.onSurfaceVariant
                )
            )
        }

        AndroidView(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth(),
            factory = { context ->
                WebView(context).apply {
                    setBackgroundColor(android.graphics.Color.parseColor("#040508"))
                    settings.javaScriptEnabled = true
                    settings.domStorageEnabled = true
                    settings.allowFileAccess = true
                    webViewClient = WebViewClient()
                    tag = targetUrl
                    loadUrl(targetUrl)
                }
            },
            update = { webView ->
                if (webView.tag != targetUrl) {
                    webView.tag = targetUrl
                    webView.loadUrl(targetUrl)
                }
            }
        )
    }
}

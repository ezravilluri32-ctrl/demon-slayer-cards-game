package com.example.game

import android.app.Application
import android.content.Context
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import kotlin.random.Random

class GameViewModel(application: Application) : AndroidViewModel(application) {

    private val appContext = application.applicationContext
    private val prefs by lazy {
        appContext.getSharedPreferences("kimetsu_card_prefs", Context.MODE_PRIVATE)
    }
    private val soundEngine = SoundEngine()
    private val _uiState = MutableStateFlow(GameUiState())
    val uiState: StateFlow<GameUiState> = _uiState.asStateFlow()

    private var aiTurnJob: Job? = null
    private var cutInClearJob: Job? = null
    private var drawnClearJob: Job? = null
    private var storyClearJob: Job? = null

    init {
        startNewGame(BattleMode.SOLO_4WAY, RulePreset.CORPS_BALANCED.config, resetMatch = true)
        viewModelScope.launch {
            val savedBest = withContext(Dispatchers.IO) {
                prefs.getInt(KEY_BEST_SCORE, 0)
            }
            // Yield one frame so MainActivity completes its initial surface transaction cleanly
            delay(140)
            _uiState.update {
                it.copy(
                    showGuidedTour = true,
                    tourStepIndex = 0,
                    bestScore = savedBest
                )
            }
        }
    }

    companion object {
        private const val KEY_TOUR_COMPLETED = "guided_tour_completed"
        private const val KEY_BEST_SCORE = "best_slayer_score"
        const val TOUR_TOTAL_STEPS = 12
    }

    fun startNewGame(
        mode: BattleMode = _uiState.value.mode,
        rulesConfig: RulesConfig = _uiState.value.rulesConfig,
        resetMatch: Boolean = true
    ) {
        aiTurnJob?.cancel()
        cutInClearJob?.cancel()
        drawnClearJob?.cancel()
        storyClearJob?.cancel()

        val prev = _uiState.value
        val fullDeck = DeckFactory.buildShuffledDeck().toMutableList()
        fun take(n: Int): List<GameCard> {
            val out = mutableListOf<GameCard>()
            repeat(n) {
                if (fullDeck.isNotEmpty()) out.add(fullDeck.removeAt(fullDeck.lastIndex))
            }
            return out
        }

        val roster = when (mode) {
            BattleMode.SOLO_1V1 -> listOf(
                PlayerState("p0", "Tanjiro Kamado", CharacterId.TANJIRO, take(7), isHuman = true),
                PlayerState("ai1", "Kokushibo", CharacterId.KOKUSHIBO, take(7), isHuman = false)
            )
            BattleMode.SOLO_3WAY -> listOf(
                PlayerState("p0", "Tanjiro Kamado", CharacterId.TANJIRO, take(7), isHuman = true),
                PlayerState("ai1", "Zenitsu Agatsuma", CharacterId.ZENITSU, take(7), isHuman = false),
                PlayerState("ai2", "Kyojuro Rengoku", CharacterId.RENGOKU, take(7), isHuman = false)
            )
            BattleMode.SOLO_4WAY -> listOf(
                PlayerState("p0", "Tanjiro Kamado", CharacterId.TANJIRO, take(7), isHuman = true),
                PlayerState("ai1", "Kokushibo", CharacterId.KOKUSHIBO, take(7), isHuman = false),
                PlayerState("ai2", "Zenitsu Agatsuma", CharacterId.ZENITSU, take(7), isHuman = false),
                PlayerState("ai3", "Kyojuro Rengoku", CharacterId.RENGOKU, take(7), isHuman = false)
            )
            BattleMode.PASS_AND_PLAY_2 -> listOf(
                PlayerState("h0", "Tanjiro", CharacterId.TANJIRO, take(7), isHuman = true),
                PlayerState("h1", "Zenitsu", CharacterId.ZENITSU, take(7), isHuman = true)
            )
            BattleMode.PASS_AND_PLAY_3 -> listOf(
                PlayerState("h0", "Tanjiro", CharacterId.TANJIRO, take(7), isHuman = true),
                PlayerState("h1", "Zenitsu", CharacterId.ZENITSU, take(7), isHuman = true),
                PlayerState("h2", "Inosuke", CharacterId.INOSUKE, take(7), isHuman = true)
            )
            BattleMode.PASS_AND_PLAY_4 -> listOf(
                PlayerState("h0", "Tanjiro", CharacterId.TANJIRO, take(7), isHuman = true),
                PlayerState("h1", "Zenitsu", CharacterId.ZENITSU, take(7), isHuman = true),
                PlayerState("h2", "Inosuke", CharacterId.INOSUKE, take(7), isHuman = true),
                PlayerState("h3", "Rengoku", CharacterId.RENGOKU, take(7), isHuman = true)
            )
        }

        // Official UNO setup: flip until a standard numbered card (0-9) starts the discard pile
        val starterIdx = fullDeck.indexOfLast { it.suit != BreathingSuit.DEMON && it.type == CardType.NUMBER }
        val starter = if (starterIdx >= 0) fullDeck.removeAt(starterIdx) else fullDeck.removeAt(fullDeck.lastIndex)

        val roundNum = if (resetMatch) 1 else prev.roundNumber + 1
        val nextMatchScores = if (resetMatch) {
            roster.associate { it.id to 0 }
        } else {
            roster.associate { it.id to (prev.matchScores[it.id] ?: 0) }
        }

        val openingLog = if (mode.isPassAndPlay) {
            "Round $roundNum (${rulesConfig.presetName}): ${roster.first().name} leads on ${starter.suit.displayName} ${starter.badgeLabel}."
        } else {
            "Round $roundNum (${rulesConfig.presetName}): Match ${starter.suit.displayName} or ${starter.badgeLabel}!"
        }

        val savedBest = prefs.getInt(KEY_BEST_SCORE, prev.bestScore)
        val keepTourOpen = prev.showGuidedTour
        _uiState.value = GameUiState(
            mode = mode,
            rulesConfig = rulesConfig,
            deck = fullDeck,
            discardPile = listOf(starter),
            players = roster,
            currentPlayerIndex = 0,
            viewerPlayerIndex = 0,
            direction = 1,
            activeSuit = starter.suit,
            soundEnabled = soundEngine.enabled,
            showGuidedTour = keepTourOpen,
            bestScore = savedBest,
            currentScore = if (resetMatch) 0 else prev.currentScore,
            roundNumber = roundNum,
            matchScores = nextMatchScores,
            battleLog = openingLog,
            battleHistory = listOf(openingLog)
        )
    }

    fun applyRulePreset(preset: RulePreset) {
        soundEngine.playCardSnap()
        startNewGame(_uiState.value.mode, preset.config, resetMatch = true)
    }

    fun updateRulesConfig(transform: (RulesConfig) -> RulesConfig) {
        soundEngine.playCardSnap()
        _uiState.update { state ->
            val updated = transform(state.rulesConfig).copy(presetName = "Custom Corps")
            val disableChain = !updated.slayerArtsEnabled
            state.copy(
                rulesConfig = updated,
                chainMode = if (disableChain) false else state.chainMode,
                selectedCardUids = if (disableChain) emptyList() else state.selectedCardUids
            )
        }
    }

    fun startNextRound() {
        val state = _uiState.value
        startNewGame(state.mode, state.rulesConfig, resetMatch = false)
    }

    fun isCardPlayable(card: GameCard, state: GameUiState = _uiState.value): Boolean {
        val top = state.topCard ?: return true
        if (state.drawStack > 0) {
            if (!state.rulesConfig.stackingEnabled) return false
            return card.type == CardType.BURN ||
                card.type == CardType.MOON4 ||
                card.type == CardType.DEFLECT ||
                card.type == CardType.HASHIRA
        }
        if (card.suit == BreathingSuit.DEMON) return true
        if (card.suit == state.activeSuit) return true
        if (card.type == CardType.NUMBER && top.type == CardType.NUMBER && card.numberValue == top.numberValue) return true
        if (card.type != CardType.NUMBER && card.type == top.type) return true
        return false
    }

    fun isCardSelectableInChain(card: GameCard, state: GameUiState = _uiState.value): Boolean {
        if (!state.rulesConfig.slayerArtsEnabled) return false
        if (!state.isViewerTurn) return false
        if (state.selectedCardUids.contains(card.uid)) return true
        val viewer = state.viewerPlayer ?: return false
        if (state.selectedCardUids.isEmpty()) return isCardPlayable(card, state)

        val lastSelected = viewer.hand.find { it.uid == state.selectedCardUids.last() } ?: return false
        return card.type == CardType.NUMBER &&
            lastSelected.type == CardType.NUMBER &&
            card.suit == lastSelected.suit &&
            card.numberValue != null &&
            lastSelected.numberValue != null &&
            card.numberValue == lastSelected.numberValue + 1
    }

    fun toggleSound() {
        val next = !_uiState.value.soundEnabled
        soundEngine.enabled = next
        _uiState.update { it.copy(soundEnabled = next) }
    }

    fun toggleInspectMode() {
        soundEngine.playCardSnap()
        _uiState.update { it.copy(inspectMode = !it.inspectMode) }
    }

    fun toggleChainMode() {
        val state = _uiState.value
        if (!state.isViewerTurn || !state.rulesConfig.slayerArtsEnabled) return
        soundEngine.playCardSnap()
        _uiState.update { it.copy(chainMode = !it.chainMode, selectedCardUids = emptyList()) }
    }

    fun openRulesModal() = _uiState.update { it.copy(showRulesModal = true) }
    fun closeRulesModal() = _uiState.update { it.copy(showRulesModal = false) }
    fun openSetupModal() = _uiState.update { it.copy(showSetupModal = true) }
    fun closeSetupModal() = _uiState.update { it.copy(showSetupModal = false) }
    fun openCodex() = _uiState.update { it.copy(showCodex = true) }
    fun closeCodex() = _uiState.update { it.copy(showCodex = false) }
    fun inspectCard(card: GameCard?) = _uiState.update { it.copy(inspectedCard = card) }
    fun dismissStoryMoment() {
        storyClearJob?.cancel()
        _uiState.update { it.copy(activeStoryMoment = null) }
    }

    fun openGuidedTour() {
        soundEngine.playCardSnap()
        _uiState.update {
            it.copy(
                showRulesModal = false,
                showSetupModal = false,
                showGuidedTour = true,
                tourStepIndex = 0
            )
        }
    }

    fun nextTourStep() {
        soundEngine.playCardSnap()
        val current = _uiState.value.tourStepIndex
        if (current + 1 >= TOUR_TOTAL_STEPS) {
            completeGuidedTour()
        } else {
            _uiState.update { it.copy(tourStepIndex = current + 1) }
        }
    }

    fun previousTourStep() {
        soundEngine.playCardSnap()
        _uiState.update { it.copy(tourStepIndex = (it.tourStepIndex - 1).coerceAtLeast(0)) }
    }

    fun jumpToTourStep(step: Int) {
        soundEngine.playCardSnap()
        _uiState.update { it.copy(tourStepIndex = step.coerceIn(0, TOUR_TOTAL_STEPS - 1)) }
    }

    fun completeGuidedTour() {
        soundEngine.playCardSnap()
        prefs.edit().putBoolean(KEY_TOUR_COMPLETED, true).apply()
        _uiState.update { it.copy(showGuidedTour = false, tourStepIndex = 0) }
    }

    private fun awardHumanScore(points: Int) {
        if (points <= 0) return
        _uiState.update { state ->
            val updated = state.currentScore + points
            val newBest = maxOf(state.bestScore, updated)
            if (newBest > state.bestScore) {
                prefs.edit().putInt(KEY_BEST_SCORE, newBest).apply()
            }
            state.copy(
                currentScore = updated,
                bestScore = newBest,
                lastScoreDelta = points
            )
        }
    }

    fun confirmPassDeviceReady() {
        soundEngine.playCardSnap()
        _uiState.update { it.copy(passDeviceTargetName = null) }
    }

    fun onCardTapped(card: GameCard) {
        val state = _uiState.value
        if (state.inspectMode) {
            inspectCard(card)
            return
        }
        if (!state.isViewerTurn) {
            postLog("Wait for your turn in the Breathing rotation.")
            return
        }

        if (state.chainMode && state.rulesConfig.slayerArtsEnabled) {
            handleChainSelection(card)
            return
        }

        if (!isCardPlayable(card, state)) {
            postLog(
                when {
                    state.drawStack > 0 && state.rulesConfig.stackingEnabled ->
                        "Counter the +${state.drawStack} stack with +2, +4, Deflect, or Hashira—or draw."
                    state.drawStack > 0 ->
                        "Stacking is OFF in ${state.rulesConfig.presetName} — tap Draw +${state.drawStack}."
                    else ->
                        "Match ${state.activeSuit.displayName} Breathing, Rank, or use a Demon/Hashira Wild."
                }
            )
            return
        }

        val playerIdx = state.currentPlayerIndex
        if (card.suit == BreathingSuit.DEMON) {
            soundEngine.playSlash(card.suit)
            val updatedPlayers = state.players.toMutableList()
            val player = updatedPlayers[playerIdx]
            val hadMatchingSuit = player.hand.any { it.uid != card.uid && it.suit == state.activeSuit }
            val newHand = player.hand.filterNot { it.uid == card.uid }
            val newGauge = if (state.rulesConfig.slayerArtsEnabled) (player.gauge + 20).coerceAtMost(100) else 0
            val staySafe = newHand.size == 1 && player.calledHinokami

            updatedPlayers[playerIdx] = player.copy(
                hand = newHand,
                gauge = newGauge,
                calledHinokami = if (newHand.size > 1) false else player.calledHinokami
            )
            _uiState.update {
                it.copy(
                    players = updatedPlayers,
                    discardPile = it.discardPile + card,
                    catchablePlayerIndex = if (newHand.size == 1 && !staySafe) playerIdx else null,
                    pendingWildPlay = PendingWildPlay(playerIdx, card, 1, hadMatchingSuit),
                    burstEvent = ParticleBurstEvent(System.nanoTime(), card.suit, 30, false)
                )
            }
            return
        }

        playCardsForPlayer(playerIdx, listOf(card))
    }

    private fun handleChainSelection(card: GameCard) {
        val state = _uiState.value
        val existingPos = state.selectedCardUids.indexOf(card.uid)
        if (existingPos >= 0) {
            soundEngine.playCardSnap()
            _uiState.update { it.copy(selectedCardUids = it.selectedCardUids.take(existingPos)) }
            return
        }

        if (state.selectedCardUids.isEmpty()) {
            if (!isCardPlayable(card, state)) {
                postLog("Your first chain card must match the active Breathing Style or Rank.")
                return
            }
            soundEngine.playCardSnap()
            _uiState.update { it.copy(selectedCardUids = listOf(card.uid)) }
            return
        }

        val viewer = state.viewerPlayer ?: return
        val prevCard = viewer.hand.find { it.uid == state.selectedCardUids.last() }
        if (
            prevCard != null &&
            prevCard.type == CardType.NUMBER &&
            card.type == CardType.NUMBER &&
            card.suit == prevCard.suit &&
            card.numberValue == (prevCard.numberValue ?: -99) + 1
        ) {
            soundEngine.playCardSnap()
            _uiState.update { it.copy(selectedCardUids = it.selectedCardUids + card.uid) }
        } else {
            val expected = prevCard?.numberValue?.plus(1)
            val suitName = prevCard?.suit?.displayName ?: "same"
            postLog(
                if (expected != null) "Chain requires $suitName Form $expected next."
                else "Only ascending numbered cards of the same Breathing Style can chain."
            )
        }
    }

    fun executeSelectedChain() {
        val state = _uiState.value
        if (!state.isViewerTurn || state.selectedCardUids.isEmpty()) return
        val viewer = state.viewerPlayer ?: return
        val cards = state.selectedCardUids.mapNotNull { uid -> viewer.hand.find { it.uid == uid } }
        if (cards.isEmpty()) return

        _uiState.update { it.copy(chainMode = false, selectedCardUids = emptyList()) }

        if (cards.size == 1 && cards.first().suit == BreathingSuit.DEMON) {
            onCardTapped(cards.first())
            return
        }

        playCardsForPlayer(state.currentPlayerIndex, cards)
    }

    fun selectWildSuit(chosenSuit: BreathingSuit) {
        val state = _uiState.value
        val pending = state.pendingWildPlay ?: return
        val previousActiveSuit = state.activeSuit
        _uiState.update { it.copy(pendingWildPlay = null) }
        resolveCardEffect(
            playerIndex = pending.playerIndex,
            lastCard = pending.card,
            chosenSuit = chosenSuit,
            chainLength = pending.chainLength,
            previousActiveSuit = previousActiveSuit,
            wildHadMatchingSuit = pending.hadMatchingSuit
        )
    }

    fun handleHumanDraw() {
        val state = _uiState.value
        if (!state.isViewerTurn) return
        val playerIdx = state.currentPlayerIndex
        soundEngine.playCardSnap()

        val count = if (state.drawStack > 0) state.drawStack else 1
        val wasStack = state.drawStack > 0
        val (drawn, nextDeck, nextDiscard) = drawCards(state.deck, state.discardPile, count)

        val updatedPlayers = state.players.toMutableList()
        val player = updatedPlayers[playerIdx]
        updatedPlayers[playerIdx] = player.copy(
            hand = player.hand + drawn,
            calledHinokami = false
        )

        val drawnIds = drawn.map { it.uid }.toSet()
        val singleDrawn = if (!wasStack && drawn.size == 1) drawn.first() else null
        val canImmediatelyPlay = singleDrawn != null && isCardPlayable(singleDrawn, state.copy(drawStack = 0))

        _uiState.update {
            it.copy(
                deck = nextDeck,
                discardPile = nextDiscard,
                players = updatedPlayers,
                drawStack = 0,
                chainMode = false,
                selectedCardUids = emptyList(),
                catchablePlayerIndex = if (it.catchablePlayerIndex == playerIdx) null else it.catchablePlayerIndex,
                recentlyDrawnUids = drawnIds,
                burstEvent = ParticleBurstEvent(
                    System.nanoTime(),
                    if (wasStack) BreathingSuit.FLAME else it.activeSuit,
                    if (wasStack) 34 else 16,
                    wasStack
                )
            )
        }
        scheduleClearDrawn()

        if (wasStack) {
            postLog("${player.name} absorbed the stack and drew ${drawn.size} cards.")
            advanceTurn(1)
            return
        }

        if (canImmediatelyPlay && singleDrawn != null) {
            if (state.rulesConfig.forcePlayDrawn) {
                postLog("Force Play! ${player.name} immediately plays ${singleDrawn.title}.")
                onCardTapped(singleDrawn)
            } else {
                postLog("${player.name} drew ${singleDrawn.title} — playable right now!")
                _uiState.update { it.copy(pendingDrawnCardPlay = singleDrawn) }
            }
            return
        }

        postLog("${player.name} drew ${drawn.firstOrNull()?.title ?: "a card"} — no play.")
        advanceTurn(1)
    }

    fun playPendingDrawnCard() {
        val state = _uiState.value
        val card = state.pendingDrawnCardPlay ?: return
        _uiState.update { it.copy(pendingDrawnCardPlay = null) }
        onCardTapped(card)
    }

    fun passAfterDrawnCard() {
        val state = _uiState.value
        if (state.pendingDrawnCardPlay == null) return
        soundEngine.playCardSnap()
        _uiState.update { it.copy(pendingDrawnCardPlay = null) }
        postLog("${state.viewerPlayer?.name ?: "Player"} kept the drawn card.")
        advanceTurn(1)
    }

    fun resolveSevenSwap(targetIndex: Int) {
        val state = _uiState.value
        if (!state.pendingSevenSwap) return
        val viewerIdx = state.currentPlayerIndex
        if (targetIndex !in state.players.indices || targetIndex == viewerIdx) return

        soundEngine.playTaiko()
        performHandSwap(viewerIdx, targetIndex)
        _uiState.update { it.copy(pendingSevenSwap = false) }

        val viewerName = state.players[viewerIdx].name
        val targetName = state.players[targetIndex].name
        triggerCutIn("七ノ型 • 手札交換", "FORM 7: HAND SWAP", BreathingSuit.WATER, state.players[viewerIdx].characterId)
        postLog("$viewerName swapped hands with $targetName (7-0 House Rule)!")
        advanceTurn(1)
    }

    fun resolvePlusFourChallenge(challenge: Boolean) {
        val state = _uiState.value
        val pending = state.pendingPlusFourChallenge ?: return
        _uiState.update { it.copy(pendingPlusFourChallenge = null) }

        val offender = state.players.getOrNull(pending.offenderIndex) ?: return
        val victim = state.players.getOrNull(pending.victimIndex) ?: return

        if (!challenge) {
            // Victim accepts the +4 draw and skips turn
            soundEngine.playCardSnap()
            val (drawn, nextDeck, nextDiscard) = drawCards(state.deck, state.discardPile, 4)
            val updatedPlayers = state.players.toMutableList()
            updatedPlayers[pending.victimIndex] = victim.copy(hand = victim.hand + drawn, calledHinokami = false)
            _uiState.update {
                it.copy(
                    deck = nextDeck,
                    discardPile = nextDiscard,
                    players = updatedPlayers,
                    drawStack = 0,
                    recentlyDrawnUids = drawn.map { c -> c.uid }.toSet()
                )
            }
            scheduleClearDrawn()
            postLog("${victim.name} accepted Moon +4 and drew 4 cards.")
            advanceTurn(1)
            return
        }

        // Official UNO +4 Bluff Challenge!
        soundEngine.playTaiko()
        if (pending.hadMatchingSuit) {
            // Caught bluffing! Offender draws 4 instead, and victim keeps their turn!
            val (drawn, nextDeck, nextDiscard) = drawCards(state.deck, state.discardPile, 4)
            val updatedPlayers = state.players.toMutableList()
            updatedPlayers[pending.offenderIndex] = offender.copy(hand = offender.hand + drawn, calledHinokami = false)
            _uiState.update {
                it.copy(
                    deck = nextDeck,
                    discardPile = nextDiscard,
                    players = updatedPlayers,
                    drawStack = 0,
                    burstEvent = ParticleBurstEvent(System.nanoTime(), BreathingSuit.THUNDER, 44, true)
                )
            }
            if (victim.isHuman) awardHumanScore(60)
            triggerCutIn("看破 • 虚偽", "BLUFF CAUGHT! +4", BreathingSuit.THUNDER, victim.characterId)
            postLog("CAUGHT! ${offender.name} held ${pending.previousActiveSuit.displayName} & drew 4 cards! ${victim.name} plays.")
        } else {
            // Clean hand! Challenger draws 6 (4 + 2 penalty) and loses turn!
            val (drawn, nextDeck, nextDiscard) = drawCards(state.deck, state.discardPile, 6)
            val updatedPlayers = state.players.toMutableList()
            updatedPlayers[pending.victimIndex] = victim.copy(hand = victim.hand + drawn, calledHinokami = false)
            _uiState.update {
                it.copy(
                    deck = nextDeck,
                    discardPile = nextDiscard,
                    players = updatedPlayers,
                    drawStack = 0,
                    recentlyDrawnUids = drawn.map { c -> c.uid }.toSet(),
                    burstEvent = ParticleBurstEvent(System.nanoTime(), BreathingSuit.DEMON, 48, true)
                )
            }
            scheduleClearDrawn()
            triggerCutIn("潔白 • 六枚引", "CLEAN HAND! DRAW 6", BreathingSuit.DEMON, offender.characterId)
            postLog("Challenge failed! ${offender.name} had no ${pending.previousActiveSuit.displayName} — ${victim.name} draws 6!")
            advanceTurn(1)
        }
    }

    fun dismissPlusFourChallengeToStack() {
        val state = _uiState.value
        if (state.pendingPlusFourChallenge == null || !state.rulesConfig.stackingEnabled) return
        soundEngine.playCardSnap()
        _uiState.update { it.copy(pendingPlusFourChallenge = null) }
        postLog("Stacking Counter! Play +2, +4, Deflect, or Hashira—or tap Draw +${state.drawStack}.")
    }

    fun callHinokami() {
        val state = _uiState.value
        val viewerIdx = state.viewerPlayerIndex
        val player = state.players.getOrNull(viewerIdx) ?: return
        if (player.calledHinokami || player.hand.size > 2) return

        soundEngine.playTaiko()
        val updatedPlayers = state.players.toMutableList()
        updatedPlayers[viewerIdx] = player.copy(calledHinokami = true)
        _uiState.update {
            it.copy(
                players = updatedPlayers,
                catchablePlayerIndex = if (it.catchablePlayerIndex == viewerIdx) null else it.catchablePlayerIndex
            )
        }
        awardHumanScore(50)
        triggerCutIn("ヒノカミ神楽", "HINOKAMI! (+50)", BreathingSuit.FLAME, player.characterId)
        postLog("${player.name} shouted HINOKAMI! Safe from +2 penalty (+50 pts).")
    }

    fun catchUnprotectedPlayer(targetIdx: Int) {
        val state = _uiState.value
        if (state.catchablePlayerIndex != targetIdx) return
        val target = state.players.getOrNull(targetIdx) ?: return
        if (target.hand.size != 1 || target.calledHinokami) {
            _uiState.update { it.copy(catchablePlayerIndex = null) }
            return
        }

        soundEngine.playTaiko()
        val (drawn, nextDeck, nextDiscard) = drawCards(state.deck, state.discardPile, 2)
        val updatedPlayers = state.players.toMutableList()
        updatedPlayers[targetIdx] = target.copy(hand = target.hand + drawn, calledHinokami = false)

        _uiState.update {
            it.copy(
                deck = nextDeck,
                discardPile = nextDiscard,
                players = updatedPlayers,
                catchablePlayerIndex = null,
                burstEvent = ParticleBurstEvent(System.nanoTime(), BreathingSuit.FLAME, 36, true)
            )
        }
        awardHumanScore(45)
        triggerCutIn("油断大敵 • +2", "CAUGHT! +2 PENALTY", BreathingSuit.FLAME, target.characterId)
        postLog("CAUGHT! ${target.name} forgot to shout HINOKAMI and drew 2 penalty cards!")
    }

    fun triggerSunBreathing() {
        val state = _uiState.value
        if (!state.isViewerTurn || !state.rulesConfig.slayerArtsEnabled) return
        val playerIdx = state.currentPlayerIndex
        val player = state.players.getOrNull(playerIdx) ?: return
        if (player.gauge < 100) return

        soundEngine.playTaiko()
        val burnCount = minOf(2, player.hand.size)
        val burnedCards = player.hand.takeLast(burnCount)
        val remainingHand = player.hand.dropLast(burnCount)

        var workingDeck = state.deck
        var workingDiscard = state.discardPile + burnedCards

        val updatedPlayers = state.players.mapIndexed { idx, p ->
            if (idx == playerIdx) {
                p.copy(
                    hand = remainingHand,
                    gauge = 0,
                    calledHinokami = if (remainingHand.size == 1) true else false
                )
            } else {
                val (drawn, nd, ndisc) = drawCards(workingDeck, workingDiscard, 1)
                workingDeck = nd
                workingDiscard = ndisc
                p.copy(hand = p.hand + drawn, calledHinokami = false)
            }
        }

        _uiState.update {
            it.copy(
                deck = workingDeck,
                discardPile = workingDiscard,
                players = updatedPlayers,
                chainMode = false,
                selectedCardUids = emptyList(),
                catchablePlayerIndex = null,
                sunBreathingsUsed = it.sunBreathingsUsed + 1,
                burstEvent = ParticleBurstEvent(
                    id = System.nanoTime(),
                    suit = BreathingSuit.FLAME,
                    count = 115,
                    shake = true,
                    chainLength = 4,
                    isChainExplosion = true
                )
            )
        }

        awardHumanScore(100)
        triggerCutIn("ヒノカミ神楽 • 円舞", "HINOKAMI KAGURA (+100)", BreathingSuit.FLAME, player.characterId)
        postLog("${player.name} unleashed Hinokami Kagura! Burned $burnCount cards (+100 pts).")

        if (checkVictory(playerIdx, lastCard = null, pendingStackToApplyFirst = 0)) return
        advanceTurn(1)
    }

    private fun playCardsForPlayer(playerIndex: Int, cardsToPlay: List<GameCard>) {
        if (cardsToPlay.isEmpty()) return
        val state = _uiState.value
        val player = state.players.getOrNull(playerIndex) ?: return
        val uidsToRemove = cardsToPlay.map { it.uid }.toSet()
        val lastCard = cardsToPlay.last()
        val chainLen = cardsToPlay.size
        val previousActiveSuit = state.activeSuit
        val wildHadMatchingSuit = lastCard.suit == BreathingSuit.DEMON &&
            player.hand.any { it.uid !in uidsToRemove && it.suit == previousActiveSuit }

        soundEngine.playSlash(lastCard.suit)

        val updatedPlayers = state.players.toMutableList()
        var newGauge = player.gauge
        if (state.rulesConfig.slayerArtsEnabled) {
            val gaugeGain = if (chainLen > 1) chainLen * 20 else 15
            newGauge = (player.gauge + gaugeGain).coerceAtMost(100)

            val power = lastCard.villainPower
            if (power != null) {
                if (power.contains("bonus gauge", ignoreCase = true)) {
                    newGauge = (newGauge + 15).coerceAtMost(100)
                } else if (
                    power.contains("Drains", true) ||
                    power.contains("Saps", true) ||
                    power.contains("Chills", true) ||
                    power.contains("Scorches", true)
                ) {
                    val nextIdx = nextIndex(playerIndex, 1, state.direction, state.players.size)
                    val rival = updatedPlayers[nextIdx]
                    updatedPlayers[nextIdx] = rival.copy(gauge = (rival.gauge - 15).coerceAtLeast(0))
                }
            }
        } else {
            newGauge = 0
        }

        val newHand = player.hand.filterNot { it.uid in uidsToRemove }

        // If AI drops to 1 card, ~65% chance it remembers to declare HINOKAMI; 35% chance it forgets so player can Catch!
        val nextCalledHinokami = when {
            newHand.size != 1 -> false
            player.calledHinokami -> true
            !player.isHuman -> Random.nextFloat() < 0.65f
            else -> false
        }
        val newlyCatchableIdx = if (newHand.size == 1 && !nextCalledHinokami) playerIndex else null

        updatedPlayers[playerIndex] = player.copy(
            hand = newHand,
            gauge = newGauge,
            calledHinokami = nextCalledHinokami
        )

        _uiState.update {
            it.copy(
                players = updatedPlayers,
                discardPile = it.discardPile + cardsToPlay,
                catchablePlayerIndex = newlyCatchableIdx,
                combosUnleashed = if (chainLen > 1 && player.isHuman) it.combosUnleashed + 1 else it.combosUnleashed
            )
        }

        if (newHand.size == 1 && nextCalledHinokami && !player.isHuman) {
            postLog("${player.name} shouted HINOKAMI! (1 card left)")
        }

        if (player.isHuman && playerIndex == state.viewerPlayerIndex) {
            val basePts = when (lastCard.type) {
                CardType.NUMBER -> 10 * chainLen
                CardType.DEFLECT, CardType.BLITZ, CardType.BURN -> 25
                CardType.MOON4, CardType.HASHIRA -> 40
            }
            val chainBonus = if (chainLen > 1) 35 * chainLen else 0
            val bdaBonus = if (state.rulesConfig.slayerArtsEnabled && lastCard.villainPower != null) 20 else 0
            awardHumanScore(basePts + chainBonus + bdaBonus)
        }

        resolveCardEffect(
            playerIndex = playerIndex,
            lastCard = lastCard,
            chosenSuit = if (lastCard.suit == BreathingSuit.DEMON) pickBestSuitForPlayer(updatedPlayers[playerIndex]) else lastCard.suit,
            chainLength = chainLen,
            previousActiveSuit = previousActiveSuit,
            wildHadMatchingSuit = wildHadMatchingSuit
        )
    }

    private fun resolveCardEffect(
        playerIndex: Int,
        lastCard: GameCard,
        chosenSuit: BreathingSuit,
        chainLength: Int,
        previousActiveSuit: BreathingSuit,
        wildHadMatchingSuit: Boolean
    ) {
        val initialState = _uiState.value
        val initialPlayer = initialState.players.getOrNull(playerIndex) ?: return
        if (initialPlayer.isHuman && lastCard.suit == BreathingSuit.DEMON) {
            awardHumanScore(40 + if (initialState.rulesConfig.slayerArtsEnabled && lastCard.villainPower != null) 20 else 0)
        }

        val state = _uiState.value
        val player = state.players.getOrNull(playerIndex) ?: return
        val priorDrawStack = state.drawStack
        var newDirection = state.direction
        var newDrawStack = state.drawStack
        var stepAdvance = 1
        var shake = chainLength > 1
        var logMsg = "${player.name} played ${chosenSuit.displayName} • ${lastCard.title}"
        val updatedPlayers = state.players.toMutableList()

        var cutInJp: String? = null
        var cutInEn: String? = null
        var cutInSuit = chosenSuit

        if (chainLength > 1) {
            soundEngine.playTaiko()
            logMsg = "${player.name} unleashed a $chainLength-Form ${chosenSuit.displayName} Chain (+${chainLength * 20}% Gauge)."
            cutInJp = "${chosenSuit.jpName} • 連撃"
            cutInEn = "$chainLength-FORM CHAIN"
        }

        when (lastCard.type) {
            CardType.DEFLECT -> {
                newDirection = -state.direction
                shake = true
                if (newDrawStack > 0) {
                    logMsg = "${player.name} deflected the +$newDrawStack stack back in reverse!"
                } else if (updatedPlayers.size == 2) {
                    // Official 2-player UNO rule: Reverse acts as Skip!
                    stepAdvance = 0
                    logMsg = "${player.name} reversed flow (2P Skip) — plays again!"
                } else {
                    logMsg = "${player.name} reversed the turn order with ${lastCard.title}."
                }
                cutInJp = "水の呼吸 • 壱ノ型"
                cutInEn = if (updatedPlayers.size == 2 && newDrawStack == 0) "DEFLECT SKIP" else "SURFACE SLASH"
                cutInSuit = BreathingSuit.WATER
            }
            CardType.BLITZ -> {
                stepAdvance = if (updatedPlayers.size == 2) 0 else 2
                shake = true
                logMsg = if (updatedPlayers.size == 2) {
                    "${player.name} struck with ${lastCard.title} — bonus turn!"
                } else {
                    "${player.name} used ${lastCard.title} — skipping the next rival!"
                }
                cutInJp = "雷の呼吸 • 壱ノ型"
                cutInEn = "THUNDERCLAP & FLASH"
                cutInSuit = BreathingSuit.THUNDER
            }
            CardType.BURN -> {
                newDrawStack += 2
                shake = true
                logMsg = if (state.rulesConfig.stackingEnabled) {
                    "${player.name} ignited ${lastCard.title} — Draw Stack is now +$newDrawStack!"
                } else {
                    "${player.name} played +2! Next rival must draw 2 and lose their turn."
                }
                cutInJp = "炎の呼吸 • 伍ノ型"
                cutInEn = "FLAME TIGER (+$newDrawStack)"
                cutInSuit = BreathingSuit.FLAME
            }
            CardType.MOON4 -> {
                newDrawStack += 4
                shake = true
                val targetIdx = nextIndex(playerIndex, 1, newDirection, updatedPlayers.size)
                if (state.rulesConfig.slayerArtsEnabled) {
                    val target = updatedPlayers[targetIdx]
                    updatedPlayers[targetIdx] = target.copy(gauge = (target.gauge - 40).coerceAtLeast(0))
                }
                logMsg = "${player.name} invoked ${lastCard.title} (+$newDrawStack) → ${chosenSuit.displayName}."
                cutInJp = "月の呼吸 • 血鬼術"
                cutInEn = "MOON BREATHING (+$newDrawStack)"
                cutInSuit = BreathingSuit.DEMON
            }
            CardType.HASHIRA -> {
                newDrawStack = 0
                logMsg = "${player.name} invoked ${lastCard.title} — shifted to ${chosenSuit.displayName}."
                cutInJp = "柱合会議 • 浄化"
                cutInEn = "HASHIRA: ${chosenSuit.displayName.uppercase()}"
                cutInSuit = BreathingSuit.DEMON
            }
            CardType.NUMBER -> Unit
        }

        val isChainExplosion = chainLength > 1

        // Rule Update 1: Breathing Type Advantage (Water > Flame > Beast > Thunder > Water)
        var advantageBonusLabel: String? = null
        if (state.rulesConfig.styleAdvantageEnabled && chosenSuit != previousActiveSuit) {
            val advText = StoryCodex.breathingAdvantageLabel(chosenSuit, previousActiveSuit)
            if (advText != null) {
                val pNow = updatedPlayers[playerIndex]
                val nextGauge = if (state.rulesConfig.slayerArtsEnabled) (pNow.gauge + 10).coerceAtMost(100) else pNow.gauge
                updatedPlayers[playerIndex] = pNow.copy(gauge = nextGauge)
                if (player.isHuman && playerIndex == state.viewerPlayerIndex) {
                    awardHumanScore(20)
                }
                advantageBonusLabel = "$advText (+10% Gauge)"
                logMsg = "$logMsg • $advText (+10% Gauge)!"
            }
        }

        // Rule Update 2: Story-on-Play, Pair Synergies & 3 Major Story Chains
        val charId = lastCard.characterArt
        val nextRecentChars = if (charId != null) {
            (state.recentCharacterChain + charId).takeLast(6)
        } else {
            state.recentCharacterChain
        }
        var storyBonusLabel: String? = advantageBonusLabel
        var triggeredStoryChain = false
        if (state.rulesConfig.storySynergiesEnabled && charId != null) {
            val majorChain = StoryCodex.checkMajorChain(nextRecentChars)
            if (majorChain != null) {
                triggeredStoryChain = true
                soundEngine.playTaiko()
                val pNow = updatedPlayers[playerIndex]
                when (majorChain.id) {
                    "mount_sagiri" -> {
                        val nextGauge = if (state.rulesConfig.slayerArtsEnabled) (pNow.gauge + 35).coerceAtMost(100) else pNow.gauge
                        updatedPlayers[playerIndex] = pNow.copy(gauge = nextGauge)
                        if (player.isHuman) awardHumanScore(80)
                    }
                    "entertainment_district" -> {
                        for (idx in updatedPlayers.indices) {
                            if (idx != playerIndex) {
                                val rival = updatedPlayers[idx]
                                updatedPlayers[idx] = rival.copy(gauge = (rival.gauge - 20).coerceAtLeast(0))
                            }
                        }
                        newDrawStack = 0
                        if (player.isHuman) awardHumanScore(80)
                    }
                    "dawn_of_the_sun" -> {
                        val nextGauge = if (state.rulesConfig.slayerArtsEnabled) 100 else pNow.gauge
                        updatedPlayers[playerIndex] = pNow.copy(gauge = nextGauge)
                        newDrawStack = 0
                        if (player.isHuman) awardHumanScore(100)
                    }
                }
                cutInJp = "絆の連撃 • 覚醒"
                cutInEn = majorChain.title.uppercase()
                shake = true
                storyBonusLabel = "Story Chain: ${majorChain.title}"
                logMsg = "STORY CHAIN! ${majorChain.title} (${majorChain.sequenceLabel}) — ${majorChain.rewardText}"
            } else {
                val pairEntry = StoryCodex.checkPairSynergy(state.recentCharacterChain.lastOrNull(), charId)
                if (pairEntry != null) {
                    val isYoriichi = charId == CharacterId.YORIICHI
                    val gaugeGain = if (isYoriichi) 20 else 15
                    val scoreGain = if (isYoriichi) 35 else 25
                    val pNow = updatedPlayers[playerIndex]
                    if (state.rulesConfig.slayerArtsEnabled) {
                        updatedPlayers[playerIndex] = pNow.copy(gauge = (pNow.gauge + gaugeGain).coerceAtMost(100))
                    }
                    if (player.isHuman) awardHumanScore(scoreGain)
                    storyBonusLabel = "Story Synergy (+$gaugeGain% Gauge)"
                    logMsg = "$logMsg • Synergy Bonus (+$gaugeGain% Gauge)!"
                }
            }
        }

        val particleCount = when {
            triggeredStoryChain -> 125
            isChainExplosion -> (68 + chainLength * 20).coerceAtMost(130)
            shake -> 44
            else -> 22
        }

        _uiState.update {
            it.copy(
                players = updatedPlayers,
                activeSuit = chosenSuit,
                direction = newDirection,
                drawStack = newDrawStack,
                recentCharacterChain = nextRecentChars,
                burstEvent = ParticleBurstEvent(
                    id = System.nanoTime(),
                    suit = cutInSuit,
                    count = particleCount,
                    shake = shake,
                    chainLength = chainLength,
                    isChainExplosion = isChainExplosion || triggeredStoryChain
                )
            )
        }

        if (cutInJp != null && cutInEn != null) {
            triggerCutIn(cutInJp, cutInEn, cutInSuit, player.characterId)
        }
        if (state.rulesConfig.storySynergiesEnabled && charId != null) {
            StoryCodex.forCharacter(charId)?.let { entry ->
                showStoryMoment(entry, charId, storyBonusLabel)
            }
        }
        postLog(logMsg)

        // Official UNO rule: if going out on a +2 or +4, next player draws those cards before scoring
        if (checkVictory(playerIndex, lastCard, newDrawStack)) return

        // House Rule: 7-0 Swaps & Rotation (only while player still has cards)
        if (state.rulesConfig.sevenZeroEnabled && lastCard.type == CardType.NUMBER) {
            when (lastCard.numberValue) {
                7 -> {
                    if (updatedPlayers.size == 2) {
                        val otherIdx = if (playerIndex == 0) 1 else 0
                        performHandSwap(playerIndex, otherIdx)
                        postLog("${player.name} played Form 7 & swapped hands with ${updatedPlayers[otherIdx].name}!")
                        triggerCutIn("七ノ型 • 手札交換", "FORM 7: HAND SWAP", chosenSuit, player.characterId)
                    } else if (player.isHuman) {
                        _uiState.update { it.copy(pendingSevenSwap = true) }
                        postLog("Form 7! Choose a rival to swap hands with.")
                        return
                    } else {
                        val bestTargetIdx = updatedPlayers.indices
                            .filter { it != playerIndex }
                            .minByOrNull { updatedPlayers[it].hand.size }
                        if (bestTargetIdx != null) {
                            performHandSwap(playerIndex, bestTargetIdx)
                            postLog("${player.name} played Form 7 & swapped hands with ${updatedPlayers[bestTargetIdx].name}!")
                            triggerCutIn("七ノ型 • 手札交換", "FORM 7: HAND SWAP", chosenSuit, player.characterId)
                        }
                    }
                }
                0 -> {
                    rotateAllHands(newDirection)
                    postLog("Zero Stance! All hands rotated ${if (newDirection == 1) "clockwise" else "counter-clockwise"}!")
                    triggerCutIn("零ノ型 • 回転", "ZERO STANCE: ROTATE", chosenSuit, player.characterId)
                }
            }
        }

        // Official +4 Challenge Flow when a fresh +4 targets the next player
        if (
            lastCard.type == CardType.MOON4 &&
            priorDrawStack == 0 &&
            state.rulesConfig.challengePlusFourEnabled &&
            updatedPlayers.size >= 2
        ) {
            val victimIdx = nextIndex(playerIndex, 1, newDirection, updatedPlayers.size)
            val victim = _uiState.value.players[victimIdx]
            if (victim.isHuman) {
                val challengeInfo = PendingPlusFourChallenge(
                    offenderIndex = playerIndex,
                    offenderName = player.name,
                    victimIndex = victimIdx,
                    previousActiveSuit = previousActiveSuit,
                    chosenSuit = chosenSuit,
                    hadMatchingSuit = wildHadMatchingSuit
                )
                advanceTurn(1, pendingChallenge = challengeInfo)
                return
            } else {
                // AI decides whether to challenge a +4
                val challengeOdds = if (player.hand.size <= 2) 0.55f else 0.25f
                if (Random.nextFloat() < challengeOdds) {
                    if (wildHadMatchingSuit) {
                        val curState = _uiState.value
                        val offenderNow = curState.players[playerIndex]
                        val (drawn, nd, ndisc) = drawCards(curState.deck, curState.discardPile, 4)
                        val modPlayers = curState.players.toMutableList()
                        modPlayers[playerIndex] = offenderNow.copy(hand = offenderNow.hand + drawn, calledHinokami = false)
                        _uiState.update {
                            it.copy(
                                deck = nd,
                                discardPile = ndisc,
                                players = modPlayers,
                                drawStack = 0
                            )
                        }
                        triggerCutIn("看破 • +4", "${victim.name.uppercase()} CAUGHT BLUFF!", BreathingSuit.THUNDER, victim.characterId)
                        postLog("${victim.name} challenged ${player.name}'s +4 and CAUGHT a bluff! ${player.name} draws 4.")
                        advanceTurn(1)
                        return
                    } else {
                        val curState = _uiState.value
                        val victimNow = curState.players[victimIdx]
                        val (drawn, nd, ndisc) = drawCards(curState.deck, curState.discardPile, 6)
                        val modPlayers = curState.players.toMutableList()
                        modPlayers[victimIdx] = victimNow.copy(hand = victimNow.hand + drawn, calledHinokami = false)
                        _uiState.update {
                            it.copy(
                                deck = nd,
                                discardPile = ndisc,
                                players = modPlayers,
                                drawStack = 0
                            )
                        }
                        postLog("${victim.name} challenged ${player.name}'s +4 & FAILED! ${victim.name} draws 6.")
                        advanceTurn(2)
                        return
                    }
                }
            }
        }

        // Classic UNO without Stacking: if +2 was played and stacking is OFF, victim immediately draws 2 and loses turn
        if (!state.rulesConfig.stackingEnabled && newDrawStack > 0 && lastCard.type == CardType.BURN) {
            val victimIdx = nextIndex(playerIndex, 1, newDirection, updatedPlayers.size)
            val curState = _uiState.value
            val victimNow = curState.players[victimIdx]
            val (drawn, nd, ndisc) = drawCards(curState.deck, curState.discardPile, newDrawStack)
            val modPlayers = curState.players.toMutableList()
            modPlayers[victimIdx] = victimNow.copy(hand = victimNow.hand + drawn, calledHinokami = false)
            _uiState.update {
                it.copy(
                    deck = nd,
                    discardPile = ndisc,
                    players = modPlayers,
                    drawStack = 0,
                    recentlyDrawnUids = if (victimIdx == it.viewerPlayerIndex) drawn.map { c -> c.uid }.toSet() else emptySet()
                )
            }
            if (victimIdx == curState.viewerPlayerIndex) scheduleClearDrawn()
            postLog("${victimNow.name} drew $newDrawStack cards from +2 and lost their turn.")
            advanceTurn(2)
            return
        }

        advanceTurn(stepAdvance)
    }

    private fun performHandSwap(idxA: Int, idxB: Int) {
        _uiState.update { state ->
            val list = state.players.toMutableList()
            val handA = list[idxA].hand
            val handB = list[idxB].hand
            list[idxA] = list[idxA].copy(hand = handB, calledHinokami = handB.size == 1)
            list[idxB] = list[idxB].copy(hand = handA, calledHinokami = handA.size == 1)
            state.copy(players = list, catchablePlayerIndex = null)
        }
    }

    private fun rotateAllHands(direction: Int) {
        _uiState.update { state ->
            val size = state.players.size
            if (size < 2) return@update state
            val originalHands = state.players.map { it.hand }
            val rotated = state.players.mapIndexed { idx, player ->
                val donorIdx = (((idx - direction) % size) + size) % size
                val newHand = originalHands[donorIdx]
                player.copy(hand = newHand, calledHinokami = newHand.size == 1)
            }
            state.copy(players = rotated, catchablePlayerIndex = null)
        }
    }

    private fun checkVictory(
        playerIndex: Int,
        lastCard: GameCard?,
        pendingStackToApplyFirst: Int
    ): Boolean {
        val state = _uiState.value
        val winner = state.players.getOrNull(playerIndex) ?: return false
        if (winner.hand.isNotEmpty()) return false

        aiTurnJob?.cancel()
        soundEngine.playTaiko()

        // Official UNO rule: if winning card is +2 or +4, next player draws before points are tallied
        var workingPlayers = state.players.toMutableList()
        var workingDeck = state.deck
        var workingDiscard = state.discardPile
        if (
            pendingStackToApplyFirst > 0 &&
            (lastCard?.type == CardType.BURN || lastCard?.type == CardType.MOON4) &&
            workingPlayers.size >= 2
        ) {
            val victimIdx = nextIndex(playerIndex, 1, state.direction, workingPlayers.size)
            val (drawn, nd, ndisc) = drawCards(workingDeck, workingDiscard, pendingStackToApplyFirst)
            workingDeck = nd
            workingDiscard = ndisc
            workingPlayers[victimIdx] = workingPlayers[victimIdx].copy(hand = workingPlayers[victimIdx].hand + drawn)
        }

        // Official UNO Scoring: sum opponents' leftover cards (0-9 face, 20 Action, 50 Wild)
        val roundUnoPts = workingPlayers
            .filterIndexed { idx, _ -> idx != playerIndex }
            .sumOf { rival -> rival.hand.sumOf { it.unoPointValue() } }

        val updatedMatchScores = state.matchScores.toMutableMap()
        val prevMatch = updatedMatchScores[winner.id] ?: 0
        val newWinnerMatchTotal = prevMatch + roundUnoPts
        updatedMatchScores[winner.id] = newWinnerMatchTotal
        val matchWon = newWinnerMatchTotal >= state.rulesConfig.matchTargetScore

        if (winner.isHuman) {
            awardHumanScore(roundUnoPts + 150)
        }

        _uiState.update {
            it.copy(
                deck = workingDeck,
                discardPile = workingDiscard,
                players = workingPlayers,
                drawStack = 0,
                isGameOver = true,
                winnerName = winner.name,
                isLocalWinner = winner.isHuman,
                isMatchWon = matchWon,
                roundUnoPoints = roundUnoPts,
                matchScores = updatedMatchScores,
                burstEvent = ParticleBurstEvent(System.nanoTime(), BreathingSuit.FLAME, 64, true)
            )
        }
        return true
    }

    private fun advanceTurn(step: Int, pendingChallenge: PendingPlusFourChallenge? = null) {
        val state = _uiState.value
        if (state.isGameOver) return

        val nextIdx = nextIndex(state.currentPlayerIndex, step, state.direction, state.players.size)
        val nextPlayer = state.players[nextIdx]

        if (state.mode.isPassAndPlay) {
            val needsHandoff = nextIdx != state.viewerPlayerIndex
            _uiState.update {
                it.copy(
                    currentPlayerIndex = nextIdx,
                    viewerPlayerIndex = nextIdx,
                    chainMode = false,
                    selectedCardUids = emptyList(),
                    pendingPlusFourChallenge = pendingChallenge,
                    passDeviceTargetName = if (needsHandoff) nextPlayer.name else null
                )
            }
            return
        }

        _uiState.update {
            it.copy(
                currentPlayerIndex = nextIdx,
                chainMode = false,
                selectedCardUids = emptyList(),
                pendingPlusFourChallenge = pendingChallenge
            )
        }

        if (!nextPlayer.isHuman) {
            scheduleAiTurn(nextIdx)
        }
    }

    private fun scheduleAiTurn(aiIdx: Int) {
        aiTurnJob?.cancel()
        aiTurnJob = viewModelScope.launch {
            delay(850)
            runAiTurn(aiIdx)
        }
    }

    private fun runAiTurn(aiIdx: Int) {
        val state = _uiState.value
        if (state.isGameOver || state.currentPlayerIndex != aiIdx) return
        val ai = state.players.getOrNull(aiIdx) ?: return

        // If a human dropped to 1 card without calling HINOKAMI, AI has a 55% chance to catch them!
        val catchIdx = state.catchablePlayerIndex
        if (catchIdx != null && catchIdx != aiIdx) {
            val target = state.players.getOrNull(catchIdx)
            if (target != null && target.hand.size == 1 && !target.calledHinokami && Random.nextFloat() < 0.55f) {
                val (drawn, nd, ndisc) = drawCards(state.deck, state.discardPile, 2)
                val modPlayers = state.players.toMutableList()
                modPlayers[catchIdx] = target.copy(hand = target.hand + drawn, calledHinokami = false)
                _uiState.update {
                    it.copy(
                        deck = nd,
                        discardPile = ndisc,
                        players = modPlayers,
                        catchablePlayerIndex = null,
                        recentlyDrawnUids = if (catchIdx == it.viewerPlayerIndex) drawn.map { c -> c.uid }.toSet() else emptySet()
                    )
                }
                if (catchIdx == state.viewerPlayerIndex) scheduleClearDrawn()
                triggerCutIn("油断大敵 • +2", "${ai.name.uppercase()} CAUGHT YOU!", BreathingSuit.FLAME, ai.characterId)
                postLog("${ai.name} caught ${target.name} without HINOKAMI! (+2 penalty cards)")
            } else {
                // Window closes once next player takes their action
                _uiState.update { it.copy(catchablePlayerIndex = null) }
            }
        }

        val freshState = _uiState.value

        // AI Hinokami Ultimate at 100% gauge when Slayer Arts ON
        if (freshState.rulesConfig.slayerArtsEnabled && ai.gauge >= 100 && ai.hand.size > 1) {
            soundEngine.playTaiko()
            val burned = ai.hand.last()
            var workingDeck = freshState.deck
            var workingDiscard = freshState.discardPile + burned
            val updatedPlayers = freshState.players.mapIndexed { idx, p ->
                if (idx == aiIdx) {
                    val rem = p.hand.dropLast(1)
                    p.copy(hand = rem, gauge = 0, calledHinokami = rem.size == 1)
                } else {
                    val (drawn, nd, ndisc) = drawCards(workingDeck, workingDiscard, 1)
                    workingDeck = nd
                    workingDiscard = ndisc
                    p.copy(hand = p.hand + drawn, calledHinokami = false)
                }
            }
            _uiState.update {
                it.copy(
                    deck = workingDeck,
                    discardPile = workingDiscard,
                    players = updatedPlayers,
                    burstEvent = ParticleBurstEvent(System.nanoTime(), BreathingSuit.FLAME, 48, true)
                )
            }
            triggerCutIn("奥義 • 全集中", "${ai.name.uppercase()} ULTIMATE", BreathingSuit.FLAME, ai.characterId)
            postLog("${ai.name} unleashed a Total Concentration Ultimate!")
            if (checkVictory(aiIdx, lastCard = null, pendingStackToApplyFirst = 0)) return
            advanceTurn(1)
            return
        }

        // Check for a 2+ card ascending chain first if Slayer Arts ON and no draw stack
        if (freshState.rulesConfig.slayerArtsEnabled && freshState.drawStack == 0) {
            val bestChain = findBestAiChain(ai.hand, freshState)
            if (bestChain.size >= 2) {
                playCardsForPlayer(aiIdx, bestChain)
                return
            }
        }

        // Pick best single playable card (prefer non-wilds first; only bluff +4 ~20% if holding active suit)
        val playable = freshState.players[aiIdx].hand.filter { isCardPlayable(it, freshState) }
        if (playable.isNotEmpty()) {
            val nonMoon4 = playable.filter { it.type != CardType.MOON4 }
            val chosen = nonMoon4.firstOrNull { it.suit != BreathingSuit.DEMON }
                ?: nonMoon4.firstOrNull()
                ?: playable.first()
            playCardsForPlayer(aiIdx, listOf(chosen))
            return
        }

        // Draw cards
        val drawCount = if (freshState.drawStack > 0) freshState.drawStack else 1
        val wasStack = freshState.drawStack > 0
        val (drawn, nextDeck, nextDiscard) = drawCards(freshState.deck, freshState.discardPile, drawCount)
        val updatedPlayers = freshState.players.toMutableList()
        val aiNow = updatedPlayers[aiIdx]
        updatedPlayers[aiIdx] = aiNow.copy(hand = aiNow.hand + drawn, calledHinokami = false)
        _uiState.update {
            it.copy(
                deck = nextDeck,
                discardPile = nextDiscard,
                players = updatedPlayers,
                drawStack = 0
            )
        }

        if (!wasStack && drawn.size == 1 && isCardPlayable(drawn.first(), _uiState.value)) {
            postLog("${aiNow.name} drew ${drawn.first().title} and played it immediately!")
            playCardsForPlayer(aiIdx, listOf(drawn.first()))
            return
        }

        postLog(
            if (wasStack) "${aiNow.name} absorbed the +$drawCount penalty stack."
            else "${aiNow.name} drew a card from Corps Supply."
        )
        advanceTurn(1)
    }

    private fun findBestAiChain(hand: List<GameCard>, state: GameUiState): List<GameCard> {
        var best = emptyList<GameCard>()
        val playableNumbers = hand.filter { it.type == CardType.NUMBER && isCardPlayable(it, state) }
        for (start in playableNumbers) {
            val chain = mutableListOf(start)
            var nextNum = (start.numberValue ?: 0) + 1
            while (true) {
                val nextCard = hand.firstOrNull {
                    it.type == CardType.NUMBER &&
                        it.suit == start.suit &&
                        it.numberValue == nextNum &&
                        chain.none { existing -> existing.uid == it.uid }
                } ?: break
                chain.add(nextCard)
                nextNum++
            }
            if (chain.size > best.size) best = chain
        }
        return best
    }

    private fun pickBestSuitForPlayer(player: PlayerState): BreathingSuit {
        return BreathingSuit.elementalSuits.maxByOrNull { suit ->
            player.hand.count { it.suit == suit }
        } ?: BreathingSuit.WATER
    }

    private fun drawCards(
        currentDeck: List<GameCard>,
        currentDiscard: List<GameCard>,
        count: Int
    ): Triple<List<GameCard>, List<GameCard>, List<GameCard>> {
        val deckMut = currentDeck.toMutableList()
        var discardMut = currentDiscard.toMutableList()
        val drawn = mutableListOf<GameCard>()

        repeat(count) {
            if (deckMut.isEmpty()) {
                if (discardMut.size <= 1) return@repeat
                val top = discardMut.removeAt(discardMut.lastIndex)
                deckMut.addAll(discardMut.shuffled())
                discardMut = mutableListOf(top)
            }
            if (deckMut.isNotEmpty()) {
                drawn.add(deckMut.removeAt(deckMut.lastIndex))
            }
        }
        return Triple(drawn, deckMut, discardMut)
    }

    private fun nextIndex(current: Int, step: Int, direction: Int, size: Int): Int {
        if (size <= 0) return 0
        return (((current + step * direction) % size) + size) % size
    }

    private fun postLog(msg: String) {
        _uiState.update {
            it.copy(
                battleLog = msg,
                battleHistory = (listOf(msg) + it.battleHistory).take(14)
            )
        }
    }

    private fun triggerCutIn(jp: String, en: String, suit: BreathingSuit, characterId: CharacterId) {
        val eventId = System.nanoTime()
        _uiState.update { it.copy(cutIn = TechniqueCutIn(eventId, jp, en, suit, characterId)) }
        cutInClearJob?.cancel()
        cutInClearJob = viewModelScope.launch {
            delay(1050)
            _uiState.update { state ->
                if (state.cutIn?.id == eventId) state.copy(cutIn = null) else state
            }
        }
    }

    private fun showStoryMoment(entry: StoryMomentEntry, characterId: CharacterId, bonusLabel: String?) {
        val eventId = System.nanoTime()
        _uiState.update {
            it.copy(activeStoryMoment = StoryMomentDisplay(eventId, entry, characterId, bonusLabel))
        }
        storyClearJob?.cancel()
        storyClearJob = viewModelScope.launch {
            delay(4800)
            _uiState.update { state ->
                if (state.activeStoryMoment?.id == eventId) state.copy(activeStoryMoment = null) else state
            }
        }
    }

    private fun scheduleClearDrawn() {
        drawnClearJob?.cancel()
        drawnClearJob = viewModelScope.launch {
            delay(650)
            _uiState.update { it.copy(recentlyDrawnUids = emptySet()) }
        }
    }
}

package com.example.game

import androidx.annotation.DrawableRes
import androidx.compose.ui.graphics.Color
import com.example.ui.theme.BeastDeep
import com.example.ui.theme.BeastMid
import com.example.ui.theme.BeastPrimary
import com.example.ui.theme.DemonDeep
import com.example.ui.theme.DemonMid
import com.example.ui.theme.DemonPrimary
import com.example.ui.theme.FlameDeep
import com.example.ui.theme.FlameMid
import com.example.ui.theme.FlamePrimary
import com.example.ui.theme.ThunderDeep
import com.example.ui.theme.ThunderMid
import com.example.ui.theme.ThunderPrimary
import com.example.ui.theme.WaterDeep
import com.example.ui.theme.WaterMid
import com.example.ui.theme.WaterPrimary

enum class BreathingSuit(
    val displayName: String,
    val jpName: String,
    val primaryColor: Color,
    val midColor: Color,
    val deepColor: Color
) {
    WATER("Water", "水の呼吸", WaterPrimary, WaterMid, WaterDeep),
    FLAME("Flame", "炎の呼吸", FlamePrimary, FlameMid, FlameDeep),
    THUNDER("Thunder", "雷の呼吸", ThunderPrimary, ThunderMid, ThunderDeep),
    BEAST("Beast", "獣の呼吸", BeastPrimary, BeastMid, BeastDeep),
    DEMON("Blood / Hashira", "血鬼術 • 柱", DemonPrimary, DemonMid, DemonDeep);

    companion object {
        val elementalSuits = listOf(WATER, FLAME, THUNDER, BEAST)
    }
}

enum class CardType {
    NUMBER,
    DEFLECT,
    BLITZ,
    BURN,
    MOON4,
    HASHIRA
}

enum class CharacterId(
    val displayName: String,
    val shortTitle: String,
    val accentColor: Color,
    val secondaryColor: Color,
    val isDemon: Boolean = false
) {
    TANJIRO("Tanjiro Kamado", "Water & Sun", Color(0xFF10B981), Color(0xFF991B1B)),
    NEZUKO("Nezuko Kamado", "Exploding Blood", Color(0xFFF472B6), Color(0xFF831843)),
    ZENITSU("Zenitsu Agatsuma", "Thunder First Form", Color(0xFFFACC15), Color(0xFFB45309)),
    INOSUKE("Inosuke Hashibira", "Beast Fang", Color(0xFF34D399), Color(0xFF1E3A8A)),
    RENGOKU("Kyojuro Rengoku", "Flame Hashira", Color(0xFFFB923C), Color(0xFF991B1B)),
    GIYU("Giyu Tomioka", "Water Hashira", Color(0xFF38BDF8), Color(0xFF0C4A6E)),
    SHINOBU("Shinobu Kocho", "Insect Hashira", Color(0xFFC084FC), Color(0xFF581C87)),
    KOKUSHIBO("Kokushibo", "Upper Moon 1", Color(0xFFE879F9), Color(0xFF3B0764), true),
    KOKUSHIBO_HUMAN("Michikatsu", "Moon Slayer", Color(0xFF38BDF8), Color(0xFF1E1B4B), true),
    MUZAN("Muzan Kibutsuji", "Demon King", Color(0xFFEF4444), Color(0xFF450A0A), true),
    AKAZA("Akaza", "Upper Moon 3", Color(0xFFFB7185), Color(0xFF9A3412), true),
    DOMA("Douma", "Upper Moon 2", Color(0xFF67E8F9), Color(0xFF0E7490), true),
    GYUTARO("Gyutaro", "Upper Moon 6", Color(0xFF84CC16), Color(0xFF14532D), true),
    HANTENGU("Hantengu", "Upper Moon 4", Color(0xFFA855F7), Color(0xFF312E81), true),
    RUI("Rui", "Lower Moon 5", Color(0xFF93C5FD), Color(0xFF1E3A8A), true),
    KAIGAKU("Kaigaku", "Upper Moon 6", Color(0xFFFACC15), Color(0xFF422006), true),
    NAKIME("Nakime", "Infinity Castle", Color(0xFFF59E0B), Color(0xFF27272A), true),
    GYOKKO("Gyokko", "Upper Moon 5", Color(0xFF34D399), Color(0xFF4C1D95), true),
    DAKI("Daki", "Eight-Layered Obi", Color(0xFFF472B6), Color(0xFF9D174D), true),
    MUKAGO("Mukago", "Lower Moon 4", Color(0xFFFDA4AF), Color(0xFF881337), true),
    KYOGAI("Kyogai", "Tsuzumi Demon", Color(0xFFF59E0B), Color(0xFF422006), true),
    SUSAMARU("Susamaru", "Temari Demon", Color(0xFFFB923C), Color(0xFF9A3412), true),
    YAHABA("Yahaba", "Arrow Demon", Color(0xFFA3E635), Color(0xFF3F6212), true),
    TAMAYO("Lady Tamayo", "Blood Bewitch", Color(0xFFC084FC), Color(0xFF312E81), false),
    KANAO("Kanao Tsuyuri", "Flower Breathing", Color(0xFFF9A8D4), Color(0xFF9D174D), false),
    OBANAI("Obanai Iguro", "Serpent Breathing", Color(0xFF4ADE80), Color(0xFF1E1B4B), false),
    MUICHIRO("Muichiro Tokito", "Mist Hashira", Color(0xFF5EEAD4), Color(0xFF0F766E), false),
    MITSURI("Mitsuri Kanroji", "Love Breathing", Color(0xFFFB7185), Color(0xFF9D174D), false),
    TENGEN("Tengen Uzui", "Sound Hashira", Color(0xFFF59E0B), Color(0xFFE11D48), false),
    GENYA("Genya Shinazugawa", "Demon Slayer", Color(0xFFA855F7), Color(0xFF7F1D1D), false),
    SANEMI("Sanemi Shinazugawa", "Wind Hashira", Color(0xFF4ADE80), Color(0xFF15803D), false),
    GYOMEI("Gyomei Himejima", "Stone Hashira", Color(0xFFD6D3D1), Color(0xFF78716C), false),
    YORIICHI("Yoriichi Tsugikuni", "Sun Breathing", Color(0xFFFDE047), Color(0xFFEF4444), false),
    HAND_DEMON("Hand Demon", "Multiple Grasping Arms", Color(0xFFA3E635), Color(0xFF7E22CE), true),
    KAGAYA("Kagaya Ubuyashiki", "Corps Leader", Color(0xFFF5B942), Color(0xFF7E22CE), false),
    ENMU("Enmu", "Lower Moon 1", Color(0xFFFB7185), Color(0xFF312E81), true),
    YUSHIRO("Yushiro", "Blindfold Charm", Color(0xFF86EFAC), Color(0xFF14532D), false),
    UROKODAKI("Sakonji Urokodaki", "Water Trainer", Color(0xFF38BDF8), Color(0xFFDC2626), false)
}

enum class BattleMode(
    val title: String,
    val subtitle: String,
    val playerCount: Int,
    val isPassAndPlay: Boolean
) {
    SOLO_1V1("1v1 Duel", "vs Kokushibo", 2, false),
    SOLO_3WAY("3-Way Bout", "Zenitsu & Rengoku", 3, false),
    SOLO_4WAY("4-Way Corps", "Full Slayer Table", 4, false),
    PASS_AND_PLAY_2("2P Pass & Play", "Local Friends", 2, true),
    PASS_AND_PLAY_3("3P Pass & Play", "Local Friends", 3, true),
    PASS_AND_PLAY_4("4P Pass & Play", "Local Friends", 4, true)
}

data class RulesConfig(
    val presetName: String = "Corps Balanced",
    val stackingEnabled: Boolean = true,
    val sevenZeroEnabled: Boolean = false,
    val challengePlusFourEnabled: Boolean = true,
    val forcePlayDrawn: Boolean = false,
    val slayerArtsEnabled: Boolean = true,
    val styleAdvantageEnabled: Boolean = true,
    val storySynergiesEnabled: Boolean = true,
    val matchTargetScore: Int = 500
)

enum class RulePreset(
    val title: String,
    val subtitle: String,
    val config: RulesConfig
) {
    CORPS_BALANCED(
        title = "Corps Balanced",
        subtitle = "UNO + Type Advantage + Story Chains",
        config = RulesConfig(
            presetName = "Corps Balanced",
            stackingEnabled = true,
            sevenZeroEnabled = false,
            challengePlusFourEnabled = true,
            forcePlayDrawn = false,
            slayerArtsEnabled = true,
            styleAdvantageEnabled = true,
            storySynergiesEnabled = true
        )
    ),
    CLASSIC_UNO(
        title = "Classic UNO",
        subtitle = "Strict 108-card Official Rules",
        config = RulesConfig(
            presetName = "Classic UNO",
            stackingEnabled = false,
            sevenZeroEnabled = false,
            challengePlusFourEnabled = true,
            forcePlayDrawn = false,
            slayerArtsEnabled = false,
            styleAdvantageEnabled = false,
            storySynergiesEnabled = false
        )
    ),
    HASHIRA_CHAOS(
        title = "Hashira Chaos",
        subtitle = "Stacking + 7-0 + Force Play + Chains",
        config = RulesConfig(
            presetName = "Hashira Chaos",
            stackingEnabled = true,
            sevenZeroEnabled = true,
            challengePlusFourEnabled = true,
            forcePlayDrawn = true,
            slayerArtsEnabled = true,
            styleAdvantageEnabled = true,
            storySynergiesEnabled = true
        )
    )
}

data class GameCard(
    val uid: String,
    val suit: BreathingSuit,
    val type: CardType,
    val numberValue: Int? = null,
    val badgeLabel: String,
    val title: String,
    val characterArt: CharacterId? = null,
    val villainPower: String? = null,
    val lore: String,
    @DrawableRes val cardArtworkRes: Int? = null
) {
    /** Official UNO point value scored from opponents' leftover cards when a round ends. */
    fun unoPointValue(): Int = when (type) {
        CardType.NUMBER -> (numberValue ?: 0).coerceIn(0, 9)
        CardType.DEFLECT, CardType.BLITZ, CardType.BURN -> 20
        CardType.HASHIRA, CardType.MOON4 -> 50
    }
}

data class PlayerState(
    val id: String,
    val name: String,
    val characterId: CharacterId,
    val hand: List<GameCard>,
    val gauge: Int = 0,
    val calledHinokami: Boolean = false,
    val isHuman: Boolean = false
)

data class PendingWildPlay(
    val playerIndex: Int,
    val card: GameCard,
    val chainLength: Int,
    val hadMatchingSuit: Boolean = false
)

data class PendingPlusFourChallenge(
    val offenderIndex: Int,
    val offenderName: String,
    val victimIndex: Int,
    val previousActiveSuit: BreathingSuit,
    val chosenSuit: BreathingSuit,
    val hadMatchingSuit: Boolean
)

data class TechniqueCutIn(
    val id: Long,
    val jpText: String,
    val enText: String,
    val suit: BreathingSuit,
    val characterId: CharacterId
)

data class StoryMomentDisplay(
    val id: Long,
    val entry: StoryMomentEntry,
    val characterId: CharacterId,
    val bonusLabel: String? = null
)

data class ParticleBurstEvent(
    val id: Long,
    val suit: BreathingSuit,
    val count: Int,
    val shake: Boolean,
    val chainLength: Int = 1,
    val isChainExplosion: Boolean = false
)

data class GameUiState(
    val mode: BattleMode = BattleMode.SOLO_4WAY,
    val rulesConfig: RulesConfig = RulesConfig(),
    val deck: List<GameCard> = emptyList(),
    val discardPile: List<GameCard> = emptyList(),
    val players: List<PlayerState> = emptyList(),
    val currentPlayerIndex: Int = 0,
    val viewerPlayerIndex: Int = 0,
    val direction: Int = 1,
    val activeSuit: BreathingSuit = BreathingSuit.WATER,
    val drawStack: Int = 0,
    val chainMode: Boolean = false,
    val inspectMode: Boolean = false,
    val selectedCardUids: List<String> = emptyList(),
    val pendingWildPlay: PendingWildPlay? = null,
    val pendingDrawnCardPlay: GameCard? = null,
    val pendingSevenSwap: Boolean = false,
    val pendingPlusFourChallenge: PendingPlusFourChallenge? = null,
    val catchablePlayerIndex: Int? = null,
    val inspectedCard: GameCard? = null,
    val showRulesModal: Boolean = false,
    val showSetupModal: Boolean = false,
    val showGuidedTour: Boolean = false,
    val showCodex: Boolean = false,
    val tourStepIndex: Int = 0,
    val passDeviceTargetName: String? = null,
    val battleLog: String = "Match Breathing Style, Rank, or chain ascending numbers.",
    val battleHistory: List<String> = emptyList(),
    val cutIn: TechniqueCutIn? = null,
    val burstEvent: ParticleBurstEvent? = null,
    val recentCharacterChain: List<CharacterId> = emptyList(),
    val activeStoryMoment: StoryMomentDisplay? = null,
    val soundEnabled: Boolean = true,
    val isGameOver: Boolean = false,
    val winnerName: String? = null,
    val isLocalWinner: Boolean = false,
    val isMatchWon: Boolean = false,
    val roundNumber: Int = 1,
    val roundUnoPoints: Int = 0,
    val matchScores: Map<String, Int> = emptyMap(),
    val combosUnleashed: Int = 0,
    val sunBreathingsUsed: Int = 0,
    val currentScore: Int = 0,
    val bestScore: Int = 0,
    val lastScoreDelta: Int = 0,
    val recentlyDrawnUids: Set<String> = emptySet()
) {
    val topCard: GameCard? get() = discardPile.lastOrNull()
    val viewerPlayer: PlayerState? get() = players.getOrNull(viewerPlayerIndex)
    val activePlayer: PlayerState? get() = players.getOrNull(currentPlayerIndex)
    val isViewerTurn: Boolean
        get() = !isGameOver &&
            passDeviceTargetName == null &&
            pendingWildPlay == null &&
            pendingPlusFourChallenge == null &&
            !pendingSevenSwap &&
            currentPlayerIndex == viewerPlayerIndex &&
            (activePlayer?.isHuman == true)
}

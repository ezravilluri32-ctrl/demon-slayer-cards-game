package com.example.game

import com.example.R

object DeckFactory {

    private data class VillainSlot(
        val value: Int,
        val title: String,
        val character: CharacterId,
        val bdaEffect: String
    )

    private val villainMap: Map<BreathingSuit, List<VillainSlot>> = mapOf(
        BreathingSuit.WATER to listOf(
            VillainSlot(2, "Rui • Lower 5", CharacterId.RUI, "Thread Prison: Saps 15% rival gauge"),
            VillainSlot(3, "Muichiro • Mist", CharacterId.MUICHIRO, "Obscuring Clouds: Saps 15% rival gauge"),
            VillainSlot(4, "Gyokko • Upper 5", CharacterId.GYOKKO, "Water Prison Pot: Saps 15% rival gauge"),
            VillainSlot(5, "Douma • Upper 2", CharacterId.DOMA, "Rime Lotus: Chills 15% rival gauge"),
            VillainSlot(6, "Shinobu • Caprice", CharacterId.SHINOBU, "Butterfly Caprice: Saps 15% rival gauge"),
            VillainSlot(7, "Urokodaki • Sagiri", CharacterId.UROKODAKI, "Tengu Blade: Saps 15% rival gauge"),
            VillainSlot(8, "Yushiro • Talisman", CharacterId.YUSHIRO, "Blindfold Charm: Saps 15% rival gauge"),
            VillainSlot(9, "Giyu • 11th Form", CharacterId.GIYU, "Dead Calm: Saps 15% rival gauge")
        ),
        BreathingSuit.FLAME to listOf(
            VillainSlot(2, "Mukago • Lower 4", CharacterId.MUKAGO, "Crimson Mirage: +15% bonus gauge"),
            VillainSlot(3, "Akaza • Upper 3", CharacterId.AKAZA, "Destructive Death: +15% bonus gauge"),
            VillainSlot(4, "Susamaru", CharacterId.SUSAMARU, "Temari Barrage: +15% bonus gauge"),
            VillainSlot(5, "Kanao • Vermilion", CharacterId.KANAO, "Flower Breathing: +15% bonus gauge"),
            VillainSlot(6, "Mitsuri • Love Whip", CharacterId.MITSURI, "Love Breathing: +15% bonus gauge"),
            VillainSlot(7, "Tanjiro • Sun Halo", CharacterId.TANJIRO, "Hinokami Kagura: +15% bonus gauge"),
            VillainSlot(8, "Yoriichi • Sun Halo", CharacterId.YORIICHI, "Sun Breathing: +15% bonus gauge"),
            VillainSlot(9, "Rengoku • 9th Form", CharacterId.RENGOKU, "Purgatory Flame: +15% bonus gauge")
        ),
        BreathingSuit.THUNDER to listOf(
            VillainSlot(3, "Kyogai • Drum", CharacterId.KYOGAI, "Drumming Room: +15% bonus gauge"),
            VillainSlot(4, "Kaigaku • Upper 6", CharacterId.KAIGAKU, "Black Lightning: Scorches 15% rival gauge"),
            VillainSlot(5, "Tengen • Musical Score", CharacterId.TENGEN, "Constant Resounding Slashes: +15% bonus gauge"),
            VillainSlot(6, "Enmu • Lower 1", CharacterId.ENMU, "Mugen Sleep: +15% bonus gauge"),
            VillainSlot(7, "Nakime • Biwa", CharacterId.NAKIME, "Infinity Castle: +15% bonus gauge"),
            VillainSlot(8, "Zenitsu • Flaming God", CharacterId.ZENITSU, "Godspeed Strike: +15% bonus gauge")
        ),
        BreathingSuit.BEAST to listOf(
            VillainSlot(1, "Hand Demon • Arms", CharacterId.HAND_DEMON, "Grasping Arms: Drains 15% rival gauge"),
            VillainSlot(2, "Yahaba • Arrows", CharacterId.YAHABA, "Koketsu Arrow: Drains 15% rival gauge"),
            VillainSlot(3, "Genya • Demon Eat", CharacterId.GENYA, "Demonic Transformation: Drains 15% rival gauge"),
            VillainSlot(4, "Gyomei • Stone", CharacterId.GYOMEI, "Volcanic Rock: Drains 15% rival gauge"),
            VillainSlot(5, "Obanai • Serpent", CharacterId.OBANAI, "Serpent Fang: Drains 15% rival gauge"),
            VillainSlot(6, "Gyutaro • Upper 6", CharacterId.GYUTARO, "Blood Sickles: Drains 15% rival gauge"),
            VillainSlot(7, "Hantengu • Upper 4", CharacterId.HANTENGU, "Emotion Clones: Drains 15% rival gauge"),
            VillainSlot(8, "Inosuke • Fang 8", CharacterId.INOSUKE, "Explosive Rush: Drains 15% rival gauge"),
            VillainSlot(9, "Sanemi • Wind Gale", CharacterId.SANEMI, "Idaten Morning Gale: Drains 15% rival gauge")
        )
    )

    /**
     * Builds the authentic 108-card Demon Slayer UNO deck:
     * - 4 Elemental Breathing Suits × (one 0 + two each of 1..9 + two DEFLECT + two BLITZ + two BURN) = 100 cards
     * - 4 HASHIRA Wilds + 4 MOON +4 Wilds = 8 cards
     * Total = 108 cards.
     */
    fun buildShuffledDeck(): List<GameCard> {
        val deck = mutableListOf<GameCard>()
        var uidCounter = 1

        BreathingSuit.elementalSuits.forEach { suit ->
            val villains = villainMap[suit].orEmpty()
            for (value in 0..9) {
                val copies = if (value == 0) 1 else 2
                val vSlot = villains.find { it.value == value }
                for (c in 0 until copies) {
                    val isSpecialCopy = vSlot != null && c == 0
                    val title = when {
                        isSpecialCopy -> vSlot!!.title
                        value == 0 -> "Zero Stance"
                        else -> "Form $value"
                    }
                    val lore = when {
                        isSpecialCopy -> "${vSlot!!.title} — ${vSlot.bdaEffect}. Links in ascending Chains & triggers 7-0 if active."
                        value == 0 -> "${suit.displayName} Stance Zero. Worth 0 pts in UNO tallies; with 7-0 House Rule ON, rotates all hands!"
                        value == 7 -> "${suit.displayName} Form 7. Worth 7 pts; with 7-0 House Rule ON, lets you swap hands with any rival!"
                        else -> "${suit.displayName} Breathing, Form $value ($value UNO pts). Match suit/number or link ascending Chains."
                    }
                    val artId = if (isSpecialCopy) vSlot!!.character else null
                    deck.add(
                        GameCard(
                            uid = "card_${uidCounter++}",
                            suit = suit,
                            type = CardType.NUMBER,
                            numberValue = value,
                            badgeLabel = value.toString(),
                            title = title,
                            characterArt = artId,
                            villainPower = if (isSpecialCopy) vSlot!!.bdaEffect else null,
                            lore = lore,
                            cardArtworkRes = artworkForCharacter(artId)
                        )
                    )
                }
            }

            repeat(2) { copy ->
                val deflectChar = if (copy == 0) CharacterId.NAKIME else null
                deck.add(
                    GameCard(
                        uid = "card_${uidCounter++}",
                        suit = suit,
                        type = CardType.DEFLECT,
                        badgeLabel = "REV",
                        title = if (copy == 0) "Nakime Shift" else "Surface Slash",
                        characterArt = deflectChar,
                        villainPower = if (copy == 0) "Infinity Castle Reverse" else null,
                        lore = "Reverse (20 UNO pts): Flips turn order. In 2-player duels acts as Skip; when Stacking is ON, reflects +2/+4 stacks.",
                        cardArtworkRes = artworkForCharacter(deflectChar)
                    )
                )
                val blitzChar = if (copy == 0) CharacterId.KYOGAI else null
                deck.add(
                    GameCard(
                        uid = "card_${uidCounter++}",
                        suit = suit,
                        type = CardType.BLITZ,
                        badgeLabel = "BLZ",
                        title = if (copy == 0) "Kyogai Drum" else "Thunder Flash",
                        characterArt = blitzChar,
                        villainPower = if (copy == 0) "Rapid Tsuzumi Skip" else null,
                        lore = "Skip (20 UNO pts): Skips the next rival's turn immediately. In 1v1 duels, grants you another turn.",
                        cardArtworkRes = artworkForCharacter(blitzChar)
                    )
                )
                val burnChar = if (copy == 0) CharacterId.DAKI else null
                deck.add(
                    GameCard(
                        uid = "card_${uidCounter++}",
                        suit = suit,
                        type = CardType.BURN,
                        badgeLabel = "+2",
                        title = if (copy == 0) "Daki Obi Slash" else "Flame Tiger",
                        characterArt = burnChar,
                        villainPower = if (copy == 0) "Eight-Layered Obi +2" else null,
                        lore = "Draw Two (20 UNO pts): Next rival draws 2 & skips—unless Stacking is ON to pass +2/+4/Deflect.",
                        cardArtworkRes = artworkForCharacter(burnChar)
                    )
                )
            }
        }

        // 4× Moon +4 Wilds & 4× Hashira Wilds
        for (c in 0 until 4) {
            val moonVariant = c % 3
            val (title, character, power, lore) = when (moonVariant) {
                0 -> Quad(
                    "Muzan Kibutsuji",
                    CharacterId.MUZAN,
                    "Demon King +4 & Drain",
                    "Wild Draw Four (50 UNO pts): Pick Breathing Style, next draws 4 & skips (-40% gauge). Legal without active suit—or bluff & risk Challenge!"
                )
                1 -> Quad(
                    "Kokushibo • True",
                    CharacterId.KOKUSHIBO,
                    "Six-Eyed Moon +4",
                    "Wild Draw Four (50 UNO pts): Pick Breathing Style, next draws 4 & skips (-40% gauge). Watch out for +4 Bluff Challenges!"
                )
                else -> Quad(
                    "Michikatsu • Moon",
                    CharacterId.KOKUSHIBO_HUMAN,
                    "Crescent Slash +4",
                    "Wild Draw Four (50 UNO pts): Pick Breathing Style, next draws 4 & skips (-40% gauge). Bluffing risks drawing 4 yourself!"
                )
            }

            deck.add(
                GameCard(
                    uid = "card_${uidCounter++}",
                    suit = BreathingSuit.DEMON,
                    type = CardType.MOON4,
                    badgeLabel = "+4",
                    title = title,
                    characterArt = character,
                    villainPower = power,
                    lore = lore,
                    cardArtworkRes = artworkForCharacter(character)
                )
            )

            val wildChar = when {
                c % 2 == 0 -> CharacterId.NEZUKO
                c == 1 -> CharacterId.TAMAYO
                else -> CharacterId.KAGAYA
            }
            val (wildTitle, wildPower, wildLore) = when (wildChar) {
                CharacterId.NEZUKO -> Triple(
                    "Nezuko Blood",
                    "Exploding Blood Cleanse",
                    "Wild (50 UNO pts): Play on any card to choose the next Breathing Style (and cleanse draw stacks when Stacking is ON)."
                )
                CharacterId.KAGAYA -> Triple(
                    "Kagaya Blessing",
                    "Wisteria Serenity",
                    "Wild (50 UNO pts): Oyakata-sama shifts the Breathing Style to any element (and cleanses draw stacks when Stacking is ON)."
                )
                else -> Triple(
                    "Tamayo Cleanse",
                    "Blood Bewitchment",
                    "Wild (50 UNO pts): Lady Tamayo's Bewitchment shifts the Breathing Style to any element (and cleanses stacks when ON)."
                )
            }
            deck.add(
                GameCard(
                    uid = "card_${uidCounter++}",
                    suit = BreathingSuit.DEMON,
                    type = CardType.HASHIRA,
                    badgeLabel = "WILD",
                    title = wildTitle,
                    characterArt = wildChar,
                    villainPower = wildPower,
                    lore = wildLore,
                    cardArtworkRes = artworkForCharacter(wildChar)
                )
            )
        }

        return deck.shuffled()
    }

    private data class Quad(
        val title: String,
        val character: CharacterId,
        val power: String,
        val lore: String
    )

    private fun artworkForCharacter(characterId: CharacterId?): Int? = when (characterId) {
        CharacterId.KOKUSHIBO -> R.drawable.card_art_kokushibo
        CharacterId.SHINOBU -> R.drawable.card_art_shinobu
        CharacterId.INOSUKE -> R.drawable.card_art_inosuke
        CharacterId.NAKIME -> R.drawable.card_art_nakime
        CharacterId.KANAO -> R.drawable.card_art_kanao
        CharacterId.OBANAI -> R.drawable.card_art_obanai
        CharacterId.MUICHIRO -> R.drawable.card_art_muichiro
        CharacterId.TANJIRO -> R.drawable.card_art_tanjiro
        CharacterId.DOMA -> R.drawable.card_art_doma
        CharacterId.MUZAN -> R.drawable.card_art_muzan
        CharacterId.MITSURI -> R.drawable.card_art_mitsuri
        CharacterId.GIYU -> R.drawable.card_art_giyu
        CharacterId.ZENITSU -> R.drawable.card_art_zenitsu
        CharacterId.NEZUKO -> R.drawable.card_art_nezuko
        CharacterId.TENGEN -> R.drawable.card_art_tengen
        CharacterId.GENYA -> R.drawable.card_art_genya
        CharacterId.SANEMI -> R.drawable.card_art_sanemi
        CharacterId.AKAZA -> R.drawable.card_art_akaza
        CharacterId.GYOMEI -> R.drawable.card_art_gyomei
        CharacterId.YORIICHI -> R.drawable.card_art_yoriichi
        CharacterId.HAND_DEMON -> R.drawable.card_art_hand_demon
        CharacterId.KYOGAI -> R.drawable.card_art_kyogai
        CharacterId.KAGAYA -> R.drawable.card_art_kagaya
        CharacterId.RUI -> R.drawable.card_art_rui
        CharacterId.GYOKKO -> R.drawable.card_art_gyokko
        CharacterId.RENGOKU -> R.drawable.card_art_rengoku
        CharacterId.SUSAMARU, CharacterId.YAHABA -> R.drawable.card_art_susamaru_yahaba
        CharacterId.DAKI, CharacterId.GYUTARO -> R.drawable.card_art_daki_gyutaro
        CharacterId.TAMAYO -> R.drawable.card_art_tamayo
        CharacterId.ENMU -> R.drawable.card_art_enmu
        CharacterId.KAIGAKU -> R.drawable.card_art_kaigaku
        CharacterId.HANTENGU -> R.drawable.card_art_hantengu
        CharacterId.YUSHIRO -> R.drawable.card_art_yushiro
        CharacterId.UROKODAKI -> R.drawable.card_art_urokodaki
        else -> null
    }
}

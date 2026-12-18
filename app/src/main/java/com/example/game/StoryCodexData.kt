package com.example.game

data class StoryMomentEntry(
    val cardId: String,
    val name: String,
    val storyMoment: String,
    val tagline: String,
    val synergyNote: String,
    val followUpFrom: List<CharacterId> = emptyList()
)

data class StoryChainDefinition(
    val id: String,
    val title: String,
    val sequenceLabel: String,
    val rewardText: String,
    val sequence: List<CharacterId>
)

data class RuleGuideSection(
    val title: String,
    val body: String
)

data class SampleStatRow(
    val name: String,
    val side: String,
    val en: Int,
    val hp: Int,
    val atk: Int,
    val def: Int,
    val spd: Int
)

data class StoryArcSummary(
    val title: String,
    val bullets: List<String>
)

data class FaqItem(
    val question: String,
    val answer: String
)

object StoryCodex {

    val allMoments: List<StoryMomentEntry> = listOf(
        // ==================== CORPS (14) ====================
        StoryMomentEntry(
            cardId = "tanjiro",
            name = "Tanjiro Kamado",
            storyMoment = "A gentle mountain charcoal seller returned home to find his entire family slaughtered by Muzan. Only his sister Nezuko survived as a demon, driving him to lift a blade and search for a cure.",
            tagline = "No storm can extinguish the kindness carried on my back.",
            synergyNote = "Played after Urokodaki: +15% Gauge & +25 Score",
            followUpFrom = listOf(CharacterId.UROKODAKI)
        ),
        StoryMomentEntry(
            cardId = "nezuko",
            name = "Nezuko Kamado",
            storyMoment = "Though cursed with demon blood, the eldest sister fought off her hunger by sleeping instead of preying on humans. She stays inside a wooden box by day and bursts out with pink flames to guard her brother.",
            tagline = "Even changed by darkness, my heart still beats as family.",
            synergyNote = "Played after Tanjiro: +15% Gauge & +25 Score",
            followUpFrom = listOf(CharacterId.TANJIRO)
        ),
        StoryMomentEntry(
            cardId = "zenitsu",
            name = "Zenitsu Agatsuma",
            storyMoment = "Orphaned and buried in debt, a frightened boy was rescued and trained by the former Thunder Hashira. Though he only mastered one sword form, terror pushes his body asleep so his blade strikes like pure lightning.",
            tagline = "One honed strike is enough when everything is on the line.",
            synergyNote = "Played after Tanjiro: +15% Gauge & +25 Score",
            followUpFrom = listOf(CharacterId.TANJIRO)
        ),
        StoryMomentEntry(
            cardId = "inosuke",
            name = "Inosuke Hashibira",
            storyMoment = "Raised by wild boars deep in the mountains, a fierce boy learned to survive by fighting beasts with his bare hands. After stealing two blades from a Slayer, he carved them jagged and invented his own feral style.",
            tagline = "Walls break when you charge straight through with both blades!",
            synergyNote = "Played after Tanjiro or Zenitsu: +15% Gauge & +25 Score",
            followUpFrom = listOf(CharacterId.TANJIRO, CharacterId.ZENITSU)
        ),
        StoryMomentEntry(
            cardId = "kanao",
            name = "Kanao Tsuyuri",
            storyMoment = "Sold into cruelty as a child, she shut down her feelings until Kanae and Shinobu Kocho took her in. For years she flipped a coin to make every choice until Tanjiro taught her to listen to her own heart.",
            tagline = "My eyes see every flicker before your blade moves.",
            synergyNote = "Played after Shinobu: +15% Gauge & +25 Score",
            followUpFrom = listOf(CharacterId.SHINOBU)
        ),
        StoryMomentEntry(
            cardId = "genya",
            name = "Genya Shinazugawa",
            storyMoment = "Powerless to use any Breathing Style, Sanemi's younger brother refused to quit after their family tragedy. He swallows demon flesh to gain brief monstrous strength and blasts foes apart with a sawed-off nichirin gun.",
            tagline = "I don't need talent—I will tear victory out with my teeth.",
            synergyNote = "Played after Sanemi: +15% Gauge & +25 Score",
            followUpFrom = listOf(CharacterId.SANEMI)
        ),
        StoryMomentEntry(
            cardId = "giyu",
            name = "Giyu Tomioka",
            storyMoment = "Saved first by his older sister and later by his friend Sabito during Final Selection, the Water Hashira carries deep survivor's guilt. He walks alone in silence while perfecting an unbreakable calm that turns attacks aside.",
            tagline = "Still water hears the ripple before the blade even falls.",
            synergyNote = "Played after Tanjiro or Urokodaki: +15% Gauge & +25 Score",
            followUpFrom = listOf(CharacterId.TANJIRO, CharacterId.UROKODAKI)
        ),
        StoryMomentEntry(
            cardId = "muichiro",
            name = "Muichiro Tokito",
            storyMoment = "After demons killed his twin brother Yuichiro, the young prodigy lost his memories and drifted through life in a fog. Reaching Hashira rank in just two months, he reclaimed his sharp focus when friends were in danger.",
            tagline = "Look closely—the mist has already circled behind you.",
            synergyNote = "Played after Tanjiro: +15% Gauge & +25 Score",
            followUpFrom = listOf(CharacterId.TANJIRO)
        ),
        StoryMomentEntry(
            cardId = "shinobu",
            name = "Shinobu Kocho",
            storyMoment = "Watching her parents and older sister die at demon hands left the Insect Hashira with quiet, burning anger. Too small to slice demon necks cleanly, she mastered wisteria poison so every light thrust becomes fatal.",
            tagline = "A gentle flutter is the last warning before the sting.",
            synergyNote = "Played after Kanao or Tamayo: +15% Gauge & +25 Score",
            followUpFrom = listOf(CharacterId.KANAO, CharacterId.TAMAYO)
        ),
        StoryMomentEntry(
            cardId = "mitsuri",
            name = "Mitsuri Kanroji",
            storyMoment = "Born with superhuman muscle density and an appetite to match, the Love Hashira hid her strength until Kagaya told her it was a gift. Wielding a ribbon-thin whip blade, she fights with joyful speed to protect everyone she cares for.",
            tagline = "Real strength shines brightest when you protect what you love.",
            synergyNote = "Played after Obanai or Kagaya: +15% Gauge & +25 Score",
            followUpFrom = listOf(CharacterId.OBANAI, CharacterId.KAGAYA)
        ),
        StoryMomentEntry(
            cardId = "obanai",
            name = "Obanai Iguro",
            storyMoment = "Raised in a cruel clan that scarred his mouth to honor a snake demon, he escaped with only his white serpent Kaburamaru. Saved by the Flame Hashira's family, he strikes with winding slashes so no demon slips away.",
            tagline = "No crevice is narrow enough to hide from my serpent blade.",
            synergyNote = "Played after Mitsuri or Rengoku: +15% Gauge & +25 Score",
            followUpFrom = listOf(CharacterId.MITSURI, CharacterId.RENGOKU)
        ),
        StoryMomentEntry(
            cardId = "sanemi",
            name = "Sanemi Shinazugawa",
            storyMoment = "Forced as a boy to strike down his own demon-turned mother to save Genya, the Wind Hashira carries scars across his whole body. He pushes his brother away out of fierce love while using intoxicating blood to hunt demons relentlessly.",
            tagline = "Stand up if you can still breathe—the wind never stops howling.",
            synergyNote = "Played after Genya or Kagaya: +15% Gauge & +25 Score",
            followUpFrom = listOf(CharacterId.GENYA, CharacterId.KAGAYA)
        ),
        StoryMomentEntry(
            cardId = "gyomei",
            name = "Gyomei Himejima",
            storyMoment = "Once a gentle blind monk caring for temple orphans, his kindness was shattered when an intruder led demons inside and the surviving child blamed him. Cleared by Kagaya, he forged his massive frame into the Corps' strongest pillar.",
            tagline = "With prayer and iron chains, not a single comrade falls today.",
            synergyNote = "Played after Kagaya: +15% Gauge & +25 Score",
            followUpFrom = listOf(CharacterId.KAGAYA)
        ),
        StoryMomentEntry(
            cardId = "tengen",
            name = "Tengen Uzui",
            storyMoment = "Born into a dying shinobi clan where siblings were forced to kill each other, he fled that cold life with his three wives. Now the Sound Hashira treats every mission as a dazzling battle to make sure his allies survive.",
            tagline = "If we're going to fight the night, make it unforgettable!",
            synergyNote = "Played after Zenitsu or Inosuke: +15% Gauge & +25 Score",
            followUpFrom = listOf(CharacterId.ZENITSU, CharacterId.INOSUKE)
        ),

        // ==================== VILLAINS (6) ====================
        StoryMomentEntry(
            cardId = "muzan",
            name = "Muzan Kibutsuji",
            storyMoment = "A sickly nobleman a thousand years ago, he murdered the doctor who saved him before learning how to conquer the sun. Since that night, the Demon King has created armies of monsters purely to hunt the Blue Spider Lily.",
            tagline = "Kneel before eternity—sunlight itself will soon obey me.",
            synergyNote = "Played after any Upper Moon: +15% Gauge & +25 Score",
            followUpFrom = listOf(CharacterId.KOKUSHIBO, CharacterId.DOMA, CharacterId.AKAZA, CharacterId.HANTENGU, CharacterId.GYOKKO, CharacterId.NAKIME)
        ),
        StoryMomentEntry(
            cardId = "kokushibo",
            name = "Kokushibo",
            storyMoment = "Born as Yoriichi's twin brother Michikatsu, envy of his sibling's unmatched gift consumed every waking thought. Craving infinite time to surpass him, he drank Muzan's blood and forged Moon Breathing's deadly crescent blades.",
            tagline = "Four hundred years of steel still chase a single shadow.",
            synergyNote = "Played after Muzan or Kaigaku: +15% Gauge & +25 Score",
            followUpFrom = listOf(CharacterId.MUZAN, CharacterId.KAIGAKU)
        ),
        StoryMomentEntry(
            cardId = "doma",
            name = "Doma",
            storyMoment = "Raised as a golden-eyed false prophet inside a cult, the boy could never feel joy, sorrow, or pain. Turned into Upper Rank Two, he devours followers with a chilling smile while pretending to save them from suffering.",
            tagline = "Why cry when eternal frost makes every sorrow vanish?",
            synergyNote = "Played after Akaza or Gyutaro: +15% Gauge & +25 Score",
            followUpFrom = listOf(CharacterId.AKAZA, CharacterId.GYUTARO, CharacterId.DAKI)
        ),
        StoryMomentEntry(
            cardId = "akaza",
            name = "Akaza",
            storyMoment = "Born Hakuji, he stole to buy medicine for his sick father and later found peace training at a humble dojo with his fiancée Koyuki. When rivals poisoned both of them, rage broke him until Muzan turned him into a warrior obsessed with strength.",
            tagline = "Only the strong earn the right to stand inside this ring.",
            synergyNote = "Played after Rengoku: +15% Gauge & +25 Score",
            followUpFrom = listOf(CharacterId.RENGOKU)
        ),
        StoryMomentEntry(
            cardId = "nakime",
            name = "Nakime",
            storyMoment = "After killing her cruel husband, a struggling musician realized her biwa sounded clearest right after taking a life. Muzan admired her deadly control of space and promoted her to Upper Four to reshape the entire Infinity Castle.",
            tagline = "One pluck of the strings turns hallways into bottomless traps.",
            synergyNote = "Played after Muzan or Kokushibo: +15% Gauge & +25 Score",
            followUpFrom = listOf(CharacterId.MUZAN, CharacterId.KOKUSHIBO)
        ),
        StoryMomentEntry(
            cardId = "kaigaku",
            name = "Kaigaku",
            storyMoment = "An orphan thief who turned off the incense at Gyomei's temple to save himself, he later trained beside Zenitsu under the same master. Refusing to die when cornered by Kokushibo, he swallowed demon blood and betrayed the Corps.",
            tagline = "Keep your honor—power goes to whoever refuses to die.",
            synergyNote = "Played after Kokushibo or Zenitsu: +15% Gauge & +25 Score",
            followUpFrom = listOf(CharacterId.KOKUSHIBO, CharacterId.ZENITSU)
        ),

        // ==================== LEGENDS (2) ====================
        StoryMomentEntry(
            cardId = "rengoku",
            name = "Kyojuro Rengoku",
            storyMoment = "Raised in a proud Flame Hashira household that fell into grief after his mother died, he mastered his family's breathing style from tattered scrolls alone. With an unshakable smile, he vowed to shield the weak no matter the cost.",
            tagline = "Let your heart roar brighter than any darkness ahead!",
            synergyNote = "Played after Tanjiro: +15% Gauge & +25 Score",
            followUpFrom = listOf(CharacterId.TANJIRO)
        ),
        StoryMomentEntry(
            cardId = "yoriichi",
            name = "Yoriichi Tsugikuni",
            storyMoment = "Born with a crimson mark and clear sight into every living body, the creator of Sun Breathing walked a quiet path of unmatched skill. He came within one heartbeat of slaying Muzan and passed his flame earrings down to Tanjiro's family.",
            tagline = "Every form of breath returns to the first sunrise.",
            synergyNote = "Played after Tanjiro or Kokushibo: +20% Gauge & +35 Score",
            followUpFrom = listOf(CharacterId.TANJIRO, CharacterId.KOKUSHIBO, CharacterId.KOKUSHIBO_HUMAN)
        ),

        // ==================== DEMONS (8) ====================
        StoryMomentEntry(
            cardId = "hantengu",
            name = "Hantengu",
            storyMoment = "A lifelong thief and murderer who swore his own hands were to blame, he never once took responsibility for his crimes. As Upper Four, every spike of fear splits his body into younger demons driven by raw emotion.",
            tagline = "It wasn't my fault—my trembling hands made me do it!",
            synergyNote = "Played after Gyokko: +15% Gauge & +25 Score",
            followUpFrom = listOf(CharacterId.GYOKKO)
        ),
        StoryMomentEntry(
            cardId = "gyokko",
            name = "Gyokko",
            storyMoment = "Obsessed with stitched fish and corpses after losing his parents at sea, the twisted loner killed a child who mocked his strange art. As Upper Five, he slips between painted pots to unleash venomous sea monsters.",
            tagline = "Stand still—your struggle will make a marvelous sculpture!",
            synergyNote = "Played after Hantengu: +15% Gauge & +25 Score",
            followUpFrom = listOf(CharacterId.HANTENGU)
        ),
        StoryMomentEntry(
            cardId = "daki_gyutaro",
            name = "Daki and Gyutaro",
            storyMoment = "Born in the poorest alley of the Yoshiwara district, big brother Gyutaro protected little sister Ume with wicked sickles. After a samurai left Ume burned and dying, Doma gave both siblings demon blood to rule Upper Six together.",
            tagline = "Touch either of us, and you face both sickles and sashes.",
            synergyNote = "Played after Doma: +15% Gauge & +25 Score",
            followUpFrom = listOf(CharacterId.DOMA)
        ),
        StoryMomentEntry(
            cardId = "enmu",
            name = "Enmu",
            storyMoment = "A cold-hearted fraud who fooled sick patients with fake treatments, he survived Muzan's brutal transformation where others burst apart. Named Lower Rank One, he weaves pleasant dreams to shatter his victims' souls on the Mugen Train.",
            tagline = "Close your eyes—your sweetest dream is my sharpest trap.",
            synergyNote = "Played after Muzan: +15% Gauge & +25 Score",
            followUpFrom = listOf(CharacterId.MUZAN)
        ),
        StoryMomentEntry(
            cardId = "rui",
            name = "Rui",
            storyMoment = "Saved from a frail life by Muzan's blood, the young demon panicked and killed his loving parents when they tried to stop his hunger. Haunted by regret, he forced weaker demons on Mt. Natagumo to play pretend as his twisted family.",
            tagline = "Break the threads of loyalty, and nothing remains.",
            synergyNote = "Played after Muzan: +15% Gauge & +25 Score",
            followUpFrom = listOf(CharacterId.MUZAN)
        ),
        StoryMomentEntry(
            cardId = "kyogai",
            name = "Kyogai",
            storyMoment = "Mocked and kicked out after a critic trampled his handwritten stories, the broken writer found grim power in drumbeats. Stripped of his Lower Six title for hitting his limit, he hunted humans inside a spinning mansion.",
            tagline = "Every beat flips the floor beneath your unsteady feet!",
            synergyNote = "Played after Rui or Enmu: +15% Gauge & +25 Score",
            followUpFrom = listOf(CharacterId.RUI, CharacterId.ENMU)
        ),
        StoryMomentEntry(
            cardId = "hand_demon",
            name = "Hand Demon",
            storyMoment = "Right after turning into a demon at Wisteria Mountain, he devoured his own brother and forgot his human name. Trapped by Urokodaki decades ago, he hunted every fox-masked student out of bitter revenge.",
            tagline = "Another fox mask? Come closer and join my collection!",
            synergyNote = "Played after Urokodaki: +15% Gauge & +25 Score",
            followUpFrom = listOf(CharacterId.UROKODAKI)
        ),
        StoryMomentEntry(
            cardId = "susamaru_yahaba",
            name = "Susamaru and Yahaba",
            storyMoment = "Two ambitious young demons tricked by Muzan into believing they stood among the Twelve Kizuki. Armed with bouncing temari balls and invisible vector arrows, they hunted Tanjiro right inside Tamayo's hidden clinic.",
            tagline = "Spinning spheres and unseen arrows leave nowhere to dodge!",
            synergyNote = "Played after Muzan: +15% Gauge & +25 Score",
            followUpFrom = listOf(CharacterId.MUZAN)
        ),

        // ==================== SUPPORT (4) ====================
        StoryMomentEntry(
            cardId = "tamayo",
            name = "Tamayo",
            storyMoment = "Tricked by Muzan with false hope of seeing her children grow up, she devoured her family in madness and swore revenge. Breaking free of his control, she spent centuries crafting cures alongside Yushiro.",
            tagline = "My science will turn the Demon King's own blood against him.",
            synergyNote = "Played after Yushiro or Shinobu: +15% Gauge & +25 Score",
            followUpFrom = listOf(CharacterId.YUSHIRO, CharacterId.SHINOBU)
        ),
        StoryMomentEntry(
            cardId = "yushiro",
            name = "Yushiro",
            storyMoment = "Dying of terminal illness, a bitter youth was saved by Lady Tamayo's gentle research rather than Muzan's curse. Fiercely protective of her, he paints eye talismans that mask allies or expose hidden illusions.",
            tagline = "Keep your eyes off Lady Tamayo if you want to keep them!",
            synergyNote = "Played after Tamayo: +15% Gauge & +25 Score",
            followUpFrom = listOf(CharacterId.TAMAYO)
        ),
        StoryMomentEntry(
            cardId = "kagaya",
            name = "Kagaya Ubuyashiki",
            storyMoment = "Born into Muzan's cursed clan and slowly blinded by inherited illness, the Corps' 97th leader treats every Slayer like his own child. His calm voice unites fierce Hashira before he detonates his own estate to trap Muzan.",
            tagline = "Human bonds endure long after flesh and stone turn to ash.",
            synergyNote = "Played after any Hashira: +15% Gauge & +25 Score",
            followUpFrom = listOf(
                CharacterId.GIYU, CharacterId.RENGOKU, CharacterId.SHINOBU,
                CharacterId.TENGEN, CharacterId.MITSURI, CharacterId.MUICHIRO,
                CharacterId.OBANAI, CharacterId.SANEMI, CharacterId.GYOMEI
            )
        ),
        StoryMomentEntry(
            cardId = "urokodaki",
            name = "Sakonji Urokodaki",
            storyMoment = "Behind a red tengu mask, the retired Water Hashira raised and trained mountain orphans like Tanjiro and Giyu. When Nezuko swore off human blood, he staked his own life on the siblings' promise.",
            tagline = "Swing until fear turns to breath, then swing once more.",
            synergyNote = "Played after Giyu or Tanjiro: +15% Gauge & +25 Score",
            followUpFrom = listOf(CharacterId.GIYU, CharacterId.TANJIRO)
        )
    )

    private val byCardId: Map<String, StoryMomentEntry> = allMoments.associateBy { it.cardId }

    fun forCardId(cardId: String): StoryMomentEntry? = byCardId[cardId]

    fun forCharacter(characterId: CharacterId?): StoryMomentEntry? = when (characterId) {
        CharacterId.TANJIRO -> byCardId["tanjiro"]
        CharacterId.NEZUKO -> byCardId["nezuko"]
        CharacterId.ZENITSU -> byCardId["zenitsu"]
        CharacterId.INOSUKE -> byCardId["inosuke"]
        CharacterId.KANAO -> byCardId["kanao"]
        CharacterId.GENYA -> byCardId["genya"]
        CharacterId.GIYU -> byCardId["giyu"]
        CharacterId.MUICHIRO -> byCardId["muichiro"]
        CharacterId.SHINOBU -> byCardId["shinobu"]
        CharacterId.MITSURI -> byCardId["mitsuri"]
        CharacterId.OBANAI -> byCardId["obanai"]
        CharacterId.SANEMI -> byCardId["sanemi"]
        CharacterId.GYOMEI -> byCardId["gyomei"]
        CharacterId.TENGEN -> byCardId["tengen"]
        CharacterId.MUZAN -> byCardId["muzan"]
        CharacterId.KOKUSHIBO, CharacterId.KOKUSHIBO_HUMAN -> byCardId["kokushibo"]
        CharacterId.DOMA -> byCardId["doma"]
        CharacterId.AKAZA -> byCardId["akaza"]
        CharacterId.NAKIME -> byCardId["nakime"]
        CharacterId.KAIGAKU -> byCardId["kaigaku"]
        CharacterId.RENGOKU -> byCardId["rengoku"]
        CharacterId.YORIICHI -> byCardId["yoriichi"]
        CharacterId.HANTENGU -> byCardId["hantengu"]
        CharacterId.GYOKKO -> byCardId["gyokko"]
        CharacterId.DAKI, CharacterId.GYUTARO -> byCardId["daki_gyutaro"]
        CharacterId.ENMU -> byCardId["enmu"]
        CharacterId.RUI -> byCardId["rui"]
        CharacterId.KYOGAI -> byCardId["kyogai"]
        CharacterId.HAND_DEMON -> byCardId["hand_demon"]
        CharacterId.SUSAMARU, CharacterId.YAHABA -> byCardId["susamaru_yahaba"]
        CharacterId.TAMAYO -> byCardId["tamayo"]
        CharacterId.YUSHIRO -> byCardId["yushiro"]
        CharacterId.KAGAYA -> byCardId["kagaya"]
        CharacterId.UROKODAKI -> byCardId["urokodaki"]
        CharacterId.MUKAGO -> null
        null -> null
    }

    val storyChains: List<StoryChainDefinition> = listOf(
        StoryChainDefinition(
            id = "mount_sagiri",
            title = "Mount Sagiri Lineage",
            sequenceLabel = "Urokodaki → Giyu → Tanjiro",
            rewardText = "Restores +35% Total Concentration Gauge, awards +80 Score, and boosts defense focus.",
            sequence = listOf(CharacterId.UROKODAKI, CharacterId.GIYU, CharacterId.TANJIRO)
        ),
        StoryChainDefinition(
            id = "entertainment_district",
            title = "Entertainment District Climax",
            sequenceLabel = "Tengen → Tanjiro → Nezuko",
            rewardText = "Saps 20% from rival gauges, awards +80 Score, and clears incoming Draw Stacks.",
            sequence = listOf(CharacterId.TENGEN, CharacterId.TANJIRO, CharacterId.NEZUKO)
        ),
        StoryChainDefinition(
            id = "dawn_of_the_sun",
            title = "Dawn of the Sun",
            sequenceLabel = "Yoriichi → Tanjiro → Kagaya",
            rewardText = "Fills Total Concentration Gauge to 100%, clears Draw Stacks, and awards +100 Score!",
            sequence = listOf(CharacterId.YORIICHI, CharacterId.TANJIRO, CharacterId.KAGAYA)
        )
    )

    fun checkMajorChain(recentChars: List<CharacterId>): StoryChainDefinition? {
        if (recentChars.size < 3) return null
        val tail = recentChars.takeLast(3)
        return storyChains.firstOrNull { it.sequence == tail }
    }

    fun checkPairSynergy(previousChar: CharacterId?, currentChar: CharacterId?): StoryMomentEntry? {
        if (previousChar == null || currentChar == null) return null
        val entry = forCharacter(currentChar) ?: return null
        return if (previousChar in entry.followUpFrom) entry else null
    }

    /** Returns a friendly message when the played Breathing Suit counters the previous active suit. */
    fun breathingAdvantageLabel(playedSuit: BreathingSuit, previousSuit: BreathingSuit): String? = when {
        playedSuit == BreathingSuit.WATER && previousSuit == BreathingSuit.FLAME -> "Water extinguishes Flame"
        playedSuit == BreathingSuit.FLAME && previousSuit == BreathingSuit.BEAST -> "Flame sears Beast"
        playedSuit == BreathingSuit.BEAST && previousSuit == BreathingSuit.THUNDER -> "Beast disrupts Thunder"
        playedSuit == BreathingSuit.THUNDER && previousSuit == BreathingSuit.WATER -> "Thunder electrifies Water"
        else -> null
    }

    val ruleSections: List<RuleGuideSection> = listOf(
        RuleGuideSection(
            title = "1. Goal of the Game",
            body = "• Two ways to win:\n" +
                "  1) In **TCG Clash Arena**, drop your opponent from **200 Life Points (LP)** to **0**, or defeat **Muzan** on the field.\n" +
                "  2) At the **Dojo Table**, empty your hand first and reach **500 Match Points** using Breathing Style combos and UNO rules."
        ),
        RuleGuideSection(
            title = "2. Two Sides (Or Mixed Deck)",
            body = "• **Demon Slayer Corps:** Slayers, Hashira, Legends, and Support allies.\n" +
                "• **Demons:** Basic Demons, Lower Moons, Upper Moons, and Muzan.\n" +
                "• **Mixed Deck:** Combine Corps and Demon cards freely to trigger special rivalries and custom combos."
        ),
        RuleGuideSection(
            title = "3. Card Types & Rank Rules",
            body = "• **Hashira / Slayer:** Core fighters with elemental Breathing Styles. Hashira gain **+20 ATK** against Basic Demons & Basic Slayers.\n" +
                "• **Demon (Basic / Lower Moon / Upper Moon):** Night fighters with end-of-turn Regeneration. Upper Moons gain **+25 ATK** and **-20 incoming damage** vs Lower Moons.\n" +
                "• **Support (Tamayo, Yushiro, Kagaya, Urokodaki):** Heal, shield, draw, or buff allies.\n" +
                "• **Legend (Rengoku, Yoriichi):** Limit 1 copy each—massive power and Sun/Flame bonuses.\n" +
                "• **Techniques & Events:** Play Breathing/Blood Art skills or field-wide Events (like *Dawn Breaks*)."
        ),
        RuleGuideSection(
            title = "4. Card Stats & Deck Rules",
            body = "• **HP** (health), **ATK** (damage), **DEF** (block), **SPD** (faster strikes first), **EN** (Energy cost).\n" +
                "• **Deck Rules:** 30-card deck, max **2 copies** per regular card (1 per Legend/Muzan), **5-card** starting hand.\n" +
                "• **Energy:** Start Turn 1 with **2 Max Energy**; gain **+2 Max Energy** each turn (up to **10**), refilled every turn."
        ),
        RuleGuideSection(
            title = "5. 5-Step Turn Flow & Combat",
            body = "1. **Draw:** Draw 1 card (Player 1 skips Draw on Turn 1).\n" +
                "2. **Gain Energy:** +2 Max Energy (up to 10) and refill Energy.\n" +
                "3. **Play:** Play characters, Support, Techniques, or Events.\n" +
                "4. **Attack:** `Damage = (ATK + Bonuses) - Defender DEF` (min 10 with Style Advantage). Higher SPD hits first; slow defenders defeated before swinging deal no counter-damage.\n" +
                "5. **End:** Surviving Demons trigger Regeneration unless stopped by Sun or Poison.\n\n" +
                "**Worked Example:** Tanjiro (120 ATK, 75 SPD, +30 Sun vs Demons = 150 ATK) attacks Hand Demon (110 HP, 80 DEF, 45 SPD). Tanjiro strikes first: `150 - 80 = 70 damage`, dropping Hand Demon to 40 HP before its counter-hit (`95 - 85 = 10`)."
        ),
        RuleGuideSection(
            title = "6. Elements, Sunlight, Regen & Duo Cards",
            body = "• **Breathing Advantages (+25 ATK in Clash / +10% Gauge in Dojo):** Water > Flame > Beast/Wind > Thunder > Water. Sun deals **+30 ATK** to Demons.\n" +
                "• **Sunlight Kills Demons:** When **Dawn Breaks** arrives (Round 10+), non-Muzan Demons without shelter are defeated!\n" +
                "• **Demon Regeneration:** Demons heal **+15 HP** (+25 for Upper Moons) each round unless hit by Sun or Poison.\n" +
                "• **Duo Cards (Daki & Gyutaro, Susamaru & Yahaba):** Fill 1 slot and strike **twice** per attack."
        ),
        RuleGuideSection(
            title = "7. Final Boss Rule: Muzan Kibutsuji",
            body = "• Muzan only enters once **3 Demons have been defeated** in battle and you spend **8 Energy** before Dawn.\n" +
                "• In Dojo Mode, Muzan's **Moon +4 Wild** drains **-40% rival Gauge** and forces a 4-card draw (risking a +4 Bluff Challenge if you still held the active Breathing Style).\n" +
                "• Defeating Muzan on the battlefield wins the match on the spot!"
        ),
        RuleGuideSection(
            title = "8. Dojo Table Rules (Active Changes)",
            body = "• **Updated Dojo Table:** Play matching Breathing Suits, ascending **2→3→4 Chains**, and **Action cards** (Deflect, Blitz, Burn +2, Hashira Wild, Moon +4).\n" +
                "• **NEW Type Advantage Bonus:** Countering the table suit (Water→Flame→Beast→Thunder→Water) grants **+10% Gauge & +20 pts**.\n" +
                "• **NEW Story-on-Play & Synergies:** Playing character cards reveals their Story Moment and triggers pair/3-card **Story Chain** bonuses!"
        )
    )

    val sampleStats: List<SampleStatRow> = listOf(
        SampleStatRow("Tanjiro Kamado", "Corps", 3, 120, 120, 85, 75),
        SampleStatRow("Kyojuro Rengoku", "Legend", 6, 160, 140, 100, 85),
        SampleStatRow("Hand Demon", "Demon", 2, 110, 95, 80, 45),
        SampleStatRow("Akaza (Upper 3)", "Upper Moon", 6, 150, 130, 95, 90),
        SampleStatRow("Tamayo", "Support", 2, 90, 40, 95, 60)
    )

    val quickStartLines: List<String> = listOf(
        "1. Pick Demon Slayer Corps, Demons, or a Mixed deck.",
        "2. In TCG Clash, both players start with 200 LP; in Dojo, aim for 0 cards & 500 pts.",
        "3. Gain +2 Max Energy each turn (2 up to 10) to summon stronger cards.",
        "4. Draw 1 card at the start of every turn.",
        "5. Play characters onto the field—higher Speed strikes first in combat.",
        "6. Use Breathing Advantages (Water > Flame > Beast > Thunder > Water) for bonus damage & Gauge.",
        "7. Calculate Clash damage as (Attacker ATK + Bonuses) minus Defender DEF.",
        "8. Stop Demon Regeneration with Sun Breathing or Poison before they heal back up.",
        "9. Trigger Story-on-Play pairs and 3-card Story Chains for huge turn swings.",
        "10. Shout HINOKAMI at 1 card in Dojo—or drop enemy LP to 0 / slay Muzan in Clash to win!"
    )

    val faqItems: List<FaqItem> = listOf(
        FaqItem(
            "Can a card attack on the turn it is played?",
            "Yes, unless the card has a Sleep or Ambush Delay effect."
        ),
        FaqItem(
            "What happens if my deck runs out of cards?",
            "Discard cards automatically reshuffle back into the Corps Supply."
        ),
        FaqItem(
            "Can Support cards (Tamayo, Yushiro, Kagaya, Urokodaki) be targeted directly?",
            "No—Support allies stay safe while you still have active fighters on the front line."
        ),
        FaqItem(
            "How many Legend or Muzan cards can I use in one deck?",
            "Maximum 1 copy of each Legend (Rengoku, Yoriichi) and 1 copy of Muzan."
        ),
        FaqItem(
            "How do I stop Demon Regeneration?",
            "Strike with Sun Breathing (Tanjiro/Yoriichi), apply Poison (Shinobu/Tamayo), or reach Dawn."
        ),
        FaqItem(
            "Can I mix Demon Slayer Corps and Demon cards in one deck?",
            "Yes! Mixed decks work anywhere, though story-linked pairs trigger extra bonuses together."
        ),
        FaqItem(
            "What if two fighters in TCG Clash have the same Speed?",
            "Both strike simultaneously instead of one knocking the other out first."
        ),
        FaqItem(
            "How does the HINOKAMI call work at the Dojo table?",
            "Tap 'Call Hinokami!' when dropping to 1 card—if you forget, rivals can Catch you for +2 penalty cards!"
        )
    )

    val oneMinuteStoryLines: List<String> = listOf(
        "1. Demons stalk the night under their immortal ruler, Muzan Kibutsuji.",
        "2. After Muzan slaughters his family, kind Tanjiro Kamado vows to cure his demon-turned sister, Nezuko.",
        "3. Trained in Water Breathing, Tanjiro joins the Corps alongside Zenitsu and Inosuke.",
        "4. Fighting alongside Hashira, they slay terrifying Lower and Upper Moon demons across Japan.",
        "5. Along the way, Tanjiro awakens Sun Breathing—the ancient style forged by Yoriichi that Muzan still fears.",
        "6. When Nezuko miraculously conquers sunlight, Muzan drags the whole Corps into the Infinity Castle.",
        "7. Slayers and Upper Moons clash in heartbreaking battles until only Muzan remains.",
        "8. Weakened by Tamayo's centuries-old poison, Muzan is forced out onto the open street.",
        "9. Every surviving Slayer holds the Demon King in place until sunrise burns him to ash.",
        "10. Nezuko turns human again, leaving behind a peaceful world free from demons."
    )

    val storyArcs: List<StoryArcSummary> = listOf(
        StoryArcSummary(
            title = "1. Tanjiro's Family & Nezuko",
            bullets = listOf(
                "Tanjiro lives peacefully selling charcoal on a snowy mountain with his mother and five siblings.",
                "While Tanjiro stays overnight in town, Muzan attacks the house and kills the entire family.",
                "Only Nezuko survives as a demon, yet she resists human blood and shields Tanjiro from Water Hashira Giyu.",
                "Moved by Nezuko's restraint, Giyu sends the siblings to his mentor Sakonji Urokodaki."
            )
        ),
        StoryArcSummary(
            title = "2. Final Selection",
            bullets = listOf(
                "Over two years on Mt. Sagiri, Urokodaki trains Tanjiro in Water Breathing alongside ghosts Sabito and Makomo.",
                "Tanjiro splits a huge boulder and enters seven-day Final Selection on wisteria-sealed Mt. Fujikasane.",
                "He defeats the Hand Demon that had hunted Urokodaki's fox-masked students for decades.",
                "Earning his black nichirin blade, Tanjiro reunites with an awakened Nezuko."
            )
        ),
        StoryArcSummary(
            title = "3. Asakusa & Rui's Mountain",
            bullets = listOf(
                "In Asakusa, Tanjiro tracks Muzan and allies with rebel demons Tamayo and Yushiro.",
                "After surviving Susamaru, Yahaba, and Kyogai, Tanjiro teams up with Zenitsu and Inosuke on Mt. Natagumo.",
                "Facing Lower Five Rui, Tanjiro awakens Hinokami Kagura (Sun Breathing) before Giyu finishes Rui.",
                "Kagaya Ubuyashiki accepts Urokodaki's life-pledge and spares Nezuko."
            )
        ),
        StoryArcSummary(
            title = "4. Mugen Train",
            bullets = listOf(
                "Tanjiro's trio joins Flame Hashira Kyojuro Rengoku aboard a train plagued by disappearances.",
                "Lower One Enmu traps all 200 passengers in sweet dreams until Tanjiro wakes and slays him.",
                "Upper Three Akaza crashes the wreckage just before sunrise.",
                "Rengoku fights Akaza with his whole heart and falls smiling as dawn drives Akaza away."
            )
        ),
        StoryArcSummary(
            title = "5. Entertainment District",
            bullets = listOf(
                "Sound Hashira Tengen Uzui leads Tanjiro, Zenitsu, and Inosuke into Yoshiwara to rescue his ninja wives.",
                "They battle Upper Six siblings Daki and Gyutaro, pushing Tanjiro to awaken his Demon Slayer Mark.",
                "Nezuko's flames neutralize poison while the Slayers behead both siblings at the exact same moment.",
                "Their victory marks the first defeat of an Upper Moon in over a century."
            )
        ),
        StoryArcSummary(
            title = "6. Swordsmith Village",
            bullets = listOf(
                "Visiting the hidden village for a new blade, Tanjiro fights beside Mitsuri, Muichiro, and Genya.",
                "Muichiro unlocks his Slayer Mark and defeats Upper Five Gyokko alone.",
                "Pursuing Upper Four Hantengu at sunrise, Tanjiro shields villagers over Nezuko.",
                "Miraculously, Nezuko survives sunlight and speaks again."
            )
        ),
        StoryArcSummary(
            title = "7. Hashira Training",
            bullets = listOf(
                "Knowing Nezuko conquered the sun, Muzan hunts her while the Corps braces for all-out war.",
                "Hashira train Slayers nonstop to awaken Demon Slayer Marks, Transparent World, and red blades.",
                "Kagaya sacrifices his own estate in a massive blast to trap Muzan alongside Tamayo's anti-demon drug."
            )
        ),
        StoryArcSummary(
            title = "8. Infinity Castle & Final Battle",
            bullets = listOf(
                "Nakime drops the Corps into the shifting Infinity Castle for desperate battles against Upper Moons.",
                "Shinobu's sacrifice poisons Doma for Kanao & Inosuke; Zenitsu defeats Kaigaku; Tanjiro & Giyu overcome Akaza.",
                "Gyomei, Sanemi, Muichiro, and Genya bring down Upper One Kokushibo before Muzan forces everyone above ground.",
                "Weakened by Tamayo's multi-stage drug, Muzan is held back by Tanjiro's Sun Breathing and surviving allies until sunrise turns him to ash—returning Nezuko to human life."
            )
        )
    )
}

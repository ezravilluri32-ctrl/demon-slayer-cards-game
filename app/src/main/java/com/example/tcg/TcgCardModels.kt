package com.example.tcg

import androidx.compose.ui.graphics.Color

enum class TcgCategory(val label: String) {
    HERO("Heroes"),
    VILLAIN("Villains"),
    SUPPORT("Support")
}

enum class TcgFrameType(val label: String) {
    CORPS_WISTERIA("Demon Slayer Corps"),
    DEMON_CRACKED("Demons"),
    LEGENDARY_HOLO("Legendary")
}

enum class TcgSceneStyle {
    FLAMING_BLACK_BLADE,
    PINK_FLAMES,
    LIGHTNING_DASH,
    BOAR_TWIN_BLADES,
    FALLING_PETALS,
    GUN_SHORT_BLADE,
    STILL_WATER,
    FIRE_DRAGON,
    BUTTERFLIES,
    TWIN_CLEAVERS_BLAST,
    WHIP_BLADE,
    DRIFTING_MIST,
    WHITE_SNAKE,
    GREEN_WHIRLWINDS,
    FLAIL_AND_AXE,
    SUNRISE_LEGENDARY,
    BLOOD_WHIPS_VOID,
    SIX_EYES_CRESCENT,
    GOLDEN_FANS_ICE,
    SNOWFLAKE_SIGIL,
    EMOTION_CLONES,
    LIVING_POTS_FISH,
    SASHES_SICKLES,
    BIWA_INFINITY_CASTLE,
    BLACK_THUNDER,
    MUGEN_TRAIN,
    SPIDER_WEB_MOON,
    TSUZUMI_DRUMS,
    WISTERIA_FOREST_ARMS,
    TEMARI_ARROWS,
    TAMAYO_APOTHECARY,
    YUSHIRO_TALISMAN,
    UBUYASHIKI_LANTERN,
    UROKODAKI_MASK
}

data class TcgCard(
    val id: String,
    val name: String,
    val faction: String,
    val rank: String,
    val category: TcgCategory,
    val frameType: TcgFrameType,
    val abilityName: String,
    val abilityEffect: String,
    val atk: Int,
    val def: Int,
    val scene: String,
    val sceneStyle: TcgSceneStyle,
    val primaryColor: Color,
    val secondaryColor: Color,
    val allowTwoCharacters: Boolean = false
) {
    val factionRankBadge: String
        get() = if (rank.equals("Legendary", ignoreCase = true)) {
            "Corps • Legendary"
        } else {
            "$faction • $rank"
        }

    fun buildMasterPrompt(): String {
        val frameLine = when (frameType) {
            TcgFrameType.CORPS_WISTERIA -> "Demon Slayer Corps = black and gold with a wisteria motif."
            TcgFrameType.DEMON_CRACKED -> "Demons = black and crimson with cracked texture."
            TcgFrameType.LEGENDARY_HOLO -> "Legendary = holographic foil."
        }
        val charCountRule = if (allowTwoCharacters) {
            "Two characters in dynamic duo composition (allow two characters), no watermark."
        } else {
            "One character only, no watermark."
        }
        return """
Design a collectible trading card, 3:4 portrait, for a Demon Slayer (Kimetsu no Yaiba) fan card game.
Art style: faithful to the ufotable anime, crisp linework, cinematic lighting, ukiyo-e inspired elemental effects.
Layout, identical on every card: character name in a brush-style banner at top; faction and rank badge top-left; large dynamic action art in the centre; ability box below with the move name and one-line effect; ATK bottom-left, DEF bottom-right.
Frame: $frameLine
Keep the character's anime-accurate face, hair, eye colour, outfit and weapon. Spell all text exactly as given. $charCountRule

CARD DETAILS:
Name: $name
Faction / Rank: $faction / $rank
Ability: $abilityName - $abilityEffect
ATK: $atk  DEF: $def
Scene: $scene
        """.trimIndent()
    }
}

object TcgRoster {
    val allCards: List<TcgCard> = listOf(
        // ==================== HEROES (16) ====================
        TcgCard(
            id = "tanjiro",
            name = "Tanjiro Kamado",
            faction = "Corps",
            rank = "Slayer",
            category = TcgCategory.HERO,
            frameType = TcgFrameType.CORPS_WISTERIA,
            abilityName = "Hinokami Kagura",
            abilityEffect = "double ATK for one turn",
            atk = 80,
            def = 70,
            scene = "Flaming black blade",
            sceneStyle = TcgSceneStyle.FLAMING_BLACK_BLADE,
            primaryColor = Color(0xFFF97316),
            secondaryColor = Color(0xFF10B981)
        ),
        TcgCard(
            id = "nezuko",
            name = "Nezuko Kamado",
            faction = "Corps",
            rank = "Demon ally",
            category = TcgCategory.HERO,
            frameType = TcgFrameType.CORPS_WISTERIA,
            abilityName = "Exploding Blood",
            abilityEffect = "burns enemy demons",
            atk = 75,
            def = 80,
            scene = "Pink flames",
            sceneStyle = TcgSceneStyle.PINK_FLAMES,
            primaryColor = Color(0xFFF472B6),
            secondaryColor = Color(0xFFBE185D)
        ),
        TcgCard(
            id = "zenitsu",
            name = "Zenitsu Agatsuma",
            faction = "Corps",
            rank = "Slayer",
            category = TcgCategory.HERO,
            frameType = TcgFrameType.CORPS_WISTERIA,
            abilityName = "Thunderclap and Flash",
            abilityEffect = "attacks first",
            atk = 85,
            def = 45,
            scene = "Asleep, lightning dash",
            sceneStyle = TcgSceneStyle.LIGHTNING_DASH,
            primaryColor = Color(0xFFFACC15),
            secondaryColor = Color(0xFFB45309)
        ),
        TcgCard(
            id = "inosuke",
            name = "Inosuke Hashibira",
            faction = "Corps",
            rank = "Slayer",
            category = TcgCategory.HERO,
            frameType = TcgFrameType.CORPS_WISTERIA,
            abilityName = "Beast Breathing",
            abilityEffect = "attacks twice",
            atk = 75,
            def = 60,
            scene = "Boar mask, twin jagged blades",
            sceneStyle = TcgSceneStyle.BOAR_TWIN_BLADES,
            primaryColor = Color(0xFF34D399),
            secondaryColor = Color(0xFF1E40AF)
        ),
        TcgCard(
            id = "kanao",
            name = "Kanao Tsuyuri",
            faction = "Corps",
            rank = "Slayer",
            category = TcgCategory.HERO,
            frameType = TcgFrameType.CORPS_WISTERIA,
            abilityName = "Flower Breathing",
            abilityEffect = "dodges one attack",
            atk = 70,
            def = 65,
            scene = "Falling petals",
            sceneStyle = TcgSceneStyle.FALLING_PETALS,
            primaryColor = Color(0xFFF9A8D4),
            secondaryColor = Color(0xFF9D174D)
        ),
        TcgCard(
            id = "genya",
            name = "Genya Shinazugawa",
            faction = "Corps",
            rank = "Slayer",
            category = TcgCategory.HERO,
            frameType = TcgFrameType.CORPS_WISTERIA,
            abilityName = "Demon Eating",
            abilityEffect = "copies an enemy trait",
            atk = 70,
            def = 75,
            scene = "Gun and short blade",
            sceneStyle = TcgSceneStyle.GUN_SHORT_BLADE,
            primaryColor = Color(0xFFA855F7),
            secondaryColor = Color(0xFF7F1D1D)
        ),
        TcgCard(
            id = "giyu",
            name = "Giyu Tomioka",
            faction = "Corps",
            rank = "Water Hashira",
            category = TcgCategory.HERO,
            frameType = TcgFrameType.CORPS_WISTERIA,
            abilityName = "Dead Calm",
            abilityEffect = "blocks all damage once",
            atk = 88,
            def = 90,
            scene = "Still water",
            sceneStyle = TcgSceneStyle.STILL_WATER,
            primaryColor = Color(0xFF38BDF8),
            secondaryColor = Color(0xFF0369A1)
        ),
        TcgCard(
            id = "rengoku",
            name = "Kyojuro Rengoku",
            faction = "Corps",
            rank = "Flame Hashira",
            category = TcgCategory.HERO,
            frameType = TcgFrameType.CORPS_WISTERIA,
            abilityName = "Rengoku",
            abilityEffect = "huge single strike",
            atk = 94,
            def = 80,
            scene = "Fire dragon",
            sceneStyle = TcgSceneStyle.FIRE_DRAGON,
            primaryColor = Color(0xFFFB923C),
            secondaryColor = Color(0xFFDC2626)
        ),
        TcgCard(
            id = "shinobu",
            name = "Shinobu Kocho",
            faction = "Corps",
            rank = "Insect Hashira",
            category = TcgCategory.HERO,
            frameType = TcgFrameType.CORPS_WISTERIA,
            abilityName = "Poison Sting",
            abilityEffect = "damage every turn",
            atk = 72,
            def = 60,
            scene = "Butterflies",
            sceneStyle = TcgSceneStyle.BUTTERFLIES,
            primaryColor = Color(0xFFC084FC),
            secondaryColor = Color(0xFF6B21A8)
        ),
        TcgCard(
            id = "tengen",
            name = "Tengen Uzui",
            faction = "Corps",
            rank = "Sound Hashira",
            category = TcgCategory.HERO,
            frameType = TcgFrameType.CORPS_WISTERIA,
            abilityName = "Musical Score",
            abilityEffect = "reveals enemy hand",
            atk = 88,
            def = 78,
            scene = "Twin cleavers, explosions",
            sceneStyle = TcgSceneStyle.TWIN_CLEAVERS_BLAST,
            primaryColor = Color(0xFFF59E0B),
            secondaryColor = Color(0xFFE11D48)
        ),
        TcgCard(
            id = "mitsuri",
            name = "Mitsuri Kanroji",
            faction = "Corps",
            rank = "Love Hashira",
            category = TcgCategory.HERO,
            frameType = TcgFrameType.CORPS_WISTERIA,
            abilityName = "Love Breathing",
            abilityEffect = "hits two targets",
            atk = 85,
            def = 76,
            scene = "Whip-like blade",
            sceneStyle = TcgSceneStyle.WHIP_BLADE,
            primaryColor = Color(0xFFFB7185),
            secondaryColor = Color(0xFF4ADE80)
        ),
        TcgCard(
            id = "muichiro",
            name = "Muichiro Tokito",
            faction = "Corps",
            rank = "Mist Hashira",
            category = TcgCategory.HERO,
            frameType = TcgFrameType.CORPS_WISTERIA,
            abilityName = "Obscuring Clouds",
            abilityEffect = "cannot be targeted",
            atk = 87,
            def = 70,
            scene = "Drifting mist",
            sceneStyle = TcgSceneStyle.DRIFTING_MIST,
            primaryColor = Color(0xFF5EEAD4),
            secondaryColor = Color(0xFF0F766E)
        ),
        TcgCard(
            id = "obanai",
            name = "Obanai Iguro",
            faction = "Corps",
            rank = "Serpent Hashira",
            category = TcgCategory.HERO,
            frameType = TcgFrameType.CORPS_WISTERIA,
            abilityName = "Winding Strike",
            abilityEffect = "ignores defence",
            atk = 86,
            def = 72,
            scene = "White snake",
            sceneStyle = TcgSceneStyle.WHITE_SNAKE,
            primaryColor = Color(0xFFE2E8F0),
            secondaryColor = Color(0xFF6366F1)
        ),
        TcgCard(
            id = "sanemi",
            name = "Sanemi Shinazugawa",
            faction = "Corps",
            rank = "Wind Hashira",
            category = TcgCategory.HERO,
            frameType = TcgFrameType.CORPS_WISTERIA,
            abilityName = "Gale Slash",
            abilityEffect = "damages all enemies",
            atk = 92,
            def = 78,
            scene = "Green whirlwinds",
            sceneStyle = TcgSceneStyle.GREEN_WHIRLWINDS,
            primaryColor = Color(0xFF4ADE80),
            secondaryColor = Color(0xFF15803D)
        ),
        TcgCard(
            id = "gyomei",
            name = "Gyomei Himejima",
            faction = "Corps",
            rank = "Stone Hashira",
            category = TcgCategory.HERO,
            frameType = TcgFrameType.CORPS_WISTERIA,
            abilityName = "Stone Skin",
            abilityEffect = "absorbs ally damage",
            atk = 96,
            def = 96,
            scene = "Flail and axe",
            sceneStyle = TcgSceneStyle.FLAIL_AND_AXE,
            primaryColor = Color(0xFFD6D3D1),
            secondaryColor = Color(0xFF78716C)
        ),
        TcgCard(
            id = "yoriichi",
            name = "Yoriichi Tsugikuni",
            faction = "Corps",
            rank = "Legendary",
            category = TcgCategory.HERO,
            frameType = TcgFrameType.LEGENDARY_HOLO,
            abilityName = "Sun Breathing",
            abilityEffect = "defeats one demon",
            atk = 100,
            def = 95,
            scene = "Sunrise",
            sceneStyle = TcgSceneStyle.SUNRISE_LEGENDARY,
            primaryColor = Color(0xFFFDE047),
            secondaryColor = Color(0xFFEF4444)
        ),

        // ==================== VILLAINS (14) ====================
        TcgCard(
            id = "muzan",
            name = "Muzan Kibutsuji",
            faction = "Demon",
            rank = "Main villain",
            category = TcgCategory.VILLAIN,
            frameType = TcgFrameType.DEMON_CRACKED,
            abilityName = "Demon King",
            abilityEffect = "revives a fallen demon",
            atk = 100,
            def = 100,
            scene = "Blood whips, dark void",
            sceneStyle = TcgSceneStyle.BLOOD_WHIPS_VOID,
            primaryColor = Color(0xFFEF4444),
            secondaryColor = Color(0xFF450A0A)
        ),
        TcgCard(
            id = "kokushibo",
            name = "Kokushibo",
            faction = "Demon",
            rank = "Upper 1",
            category = TcgCategory.VILLAIN,
            frameType = TcgFrameType.DEMON_CRACKED,
            abilityName = "Moon Breathing",
            abilityEffect = "hits all heroes",
            atk = 98,
            def = 94,
            scene = "Six eyes, crescent slashes",
            sceneStyle = TcgSceneStyle.SIX_EYES_CRESCENT,
            primaryColor = Color(0xFFE879F9),
            secondaryColor = Color(0xFF581C87)
        ),
        TcgCard(
            id = "doma",
            name = "Doma",
            faction = "Demon",
            rank = "Upper 2",
            category = TcgCategory.VILLAIN,
            frameType = TcgFrameType.DEMON_CRACKED,
            abilityName = "Frozen Lotus",
            abilityEffect = "freezes a turn",
            atk = 94,
            def = 90,
            scene = "Golden fans, ice",
            sceneStyle = TcgSceneStyle.GOLDEN_FANS_ICE,
            primaryColor = Color(0xFF67E8F9),
            secondaryColor = Color(0xFFF5B942)
        ),
        TcgCard(
            id = "akaza",
            name = "Akaza",
            faction = "Demon",
            rank = "Upper 3",
            category = TcgCategory.VILLAIN,
            frameType = TcgFrameType.DEMON_CRACKED,
            abilityName = "Compass Needle",
            abilityEffect = "never misses",
            atk = 95,
            def = 88,
            scene = "Snowflake sigil",
            sceneStyle = TcgSceneStyle.SNOWFLAKE_SIGIL,
            primaryColor = Color(0xFFFB7185),
            secondaryColor = Color(0xFF38BDF8)
        ),
        TcgCard(
            id = "hantengu",
            name = "Hantengu",
            faction = "Demon",
            rank = "Upper 4",
            category = TcgCategory.VILLAIN,
            frameType = TcgFrameType.DEMON_CRACKED,
            abilityName = "Emotion Split",
            abilityEffect = "summons clones",
            atk = 78,
            def = 92,
            scene = "Cowering, clones behind",
            sceneStyle = TcgSceneStyle.EMOTION_CLONES,
            primaryColor = Color(0xFFA855F7),
            secondaryColor = Color(0xFFDC2626)
        ),
        TcgCard(
            id = "gyokko",
            name = "Gyokko",
            faction = "Demon",
            rank = "Upper 5",
            category = TcgCategory.VILLAIN,
            frameType = TcgFrameType.DEMON_CRACKED,
            abilityName = "Pot Warp",
            abilityEffect = "escapes attacks",
            atk = 76,
            def = 70,
            scene = "Living pots, fish",
            sceneStyle = TcgSceneStyle.LIVING_POTS_FISH,
            primaryColor = Color(0xFF2DD4BF),
            secondaryColor = Color(0xFF7E22CE)
        ),
        TcgCard(
            id = "daki_gyutaro",
            name = "Daki and Gyutaro",
            faction = "Demon",
            rank = "Upper 6",
            category = TcgCategory.VILLAIN,
            frameType = TcgFrameType.DEMON_CRACKED,
            abilityName = "Sibling Bond",
            abilityEffect = "both must fall",
            atk = 88,
            def = 85,
            scene = "Sashes and blood sickles (allow two characters)",
            sceneStyle = TcgSceneStyle.SASHES_SICKLES,
            primaryColor = Color(0xFFF472B6),
            secondaryColor = Color(0xFF84CC16),
            allowTwoCharacters = true
        ),
        TcgCard(
            id = "nakime",
            name = "Nakime",
            faction = "Demon",
            rank = "New Upper 4",
            category = TcgCategory.VILLAIN,
            frameType = TcgFrameType.DEMON_CRACKED,
            abilityName = "Infinity Castle",
            abilityEffect = "swaps cards",
            atk = 40,
            def = 85,
            scene = "Biwa, shifting rooms",
            sceneStyle = TcgSceneStyle.BIWA_INFINITY_CASTLE,
            primaryColor = Color(0xFFF59E0B),
            secondaryColor = Color(0xFF78350F)
        ),
        TcgCard(
            id = "kaigaku",
            name = "Kaigaku",
            faction = "Demon",
            rank = "New Upper 6",
            category = TcgCategory.VILLAIN,
            frameType = TcgFrameType.DEMON_CRACKED,
            abilityName = "Black Lightning",
            abilityEffect = "decays defence",
            atk = 82,
            def = 68,
            scene = "Black thunder",
            sceneStyle = TcgSceneStyle.BLACK_THUNDER,
            primaryColor = Color(0xFF38BDF8),
            secondaryColor = Color(0xFF1E1B4B)
        ),
        TcgCard(
            id = "enmu",
            name = "Enmu",
            faction = "Demon",
            rank = "Lower 1",
            category = TcgCategory.VILLAIN,
            frameType = TcgFrameType.DEMON_CRACKED,
            abilityName = "Sleep",
            abilityEffect = "enemy skips a turn",
            atk = 65,
            def = 55,
            scene = "Mugen Train",
            sceneStyle = TcgSceneStyle.MUGEN_TRAIN,
            primaryColor = Color(0xFFFB7185),
            secondaryColor = Color(0xFF312E81)
        ),
        TcgCard(
            id = "rui",
            name = "Rui",
            faction = "Demon",
            rank = "Lower 5",
            category = TcgCategory.VILLAIN,
            frameType = TcgFrameType.DEMON_CRACKED,
            abilityName = "Thread Prison",
            abilityEffect = "traps a card",
            atk = 68,
            def = 65,
            scene = "Spider web, moon",
            sceneStyle = TcgSceneStyle.SPIDER_WEB_MOON,
            primaryColor = Color(0xFFE2E8F0),
            secondaryColor = Color(0xFFDC2626)
        ),
        TcgCard(
            id = "kyogai",
            name = "Kyogai",
            faction = "Demon",
            rank = "Former Lower 6",
            category = TcgCategory.VILLAIN,
            frameType = TcgFrameType.DEMON_CRACKED,
            abilityName = "Drum Shift",
            abilityEffect = "rotates the field",
            atk = 55,
            def = 50,
            scene = "Drums on body",
            sceneStyle = TcgSceneStyle.TSUZUMI_DRUMS,
            primaryColor = Color(0xFFF59E0B),
            secondaryColor = Color(0xFF991B1B)
        ),
        TcgCard(
            id = "hand_demon",
            name = "Hand Demon",
            faction = "Demon",
            rank = "Basic",
            category = TcgCategory.VILLAIN,
            frameType = TcgFrameType.DEMON_CRACKED,
            abilityName = "Many Arms",
            abilityEffect = "blocks attacks",
            atk = 40,
            def = 60,
            scene = "Wisteria forest",
            sceneStyle = TcgSceneStyle.WISTERIA_FOREST_ARMS,
            primaryColor = Color(0xFFA3E635),
            secondaryColor = Color(0xFF7E22CE)
        ),
        TcgCard(
            id = "susamaru_yahaba",
            name = "Susamaru and Yahaba",
            faction = "Demon",
            rank = "Basic",
            category = TcgCategory.VILLAIN,
            frameType = TcgFrameType.DEMON_CRACKED,
            abilityName = "Arrow Ball",
            abilityEffect = "ranged combo",
            atk = 52,
            def = 40,
            scene = "Temari and arrows (allow two)",
            sceneStyle = TcgSceneStyle.TEMARI_ARROWS,
            primaryColor = Color(0xFFFB923C),
            secondaryColor = Color(0xFFDC2626),
            allowTwoCharacters = true
        ),

        // ==================== SUPPORT (4) ====================
        TcgCard(
            id = "tamayo",
            name = "Tamayo",
            faction = "Corps",
            rank = "Support",
            category = TcgCategory.SUPPORT,
            frameType = TcgFrameType.CORPS_WISTERIA,
            abilityName = "Blood Bewitchment",
            abilityEffect = "heal",
            atk = 35,
            def = 82,
            scene = "Wisteria apothecary mist",
            sceneStyle = TcgSceneStyle.TAMAYO_APOTHECARY,
            primaryColor = Color(0xFFC084FC),
            secondaryColor = Color(0xFF4C1D95)
        ),
        TcgCard(
            id = "yushiro",
            name = "Yushiro",
            faction = "Corps",
            rank = "Support",
            category = TcgCategory.SUPPORT,
            frameType = TcgFrameType.CORPS_WISTERIA,
            abilityName = "Blindfold Charm",
            abilityEffect = "hide a card",
            atk = 45,
            def = 74,
            scene = "Paper talisman, invisibility veil",
            sceneStyle = TcgSceneStyle.YUSHIRO_TALISMAN,
            primaryColor = Color(0xFF86EFAC),
            secondaryColor = Color(0xFF14532D)
        ),
        TcgCard(
            id = "kagaya",
            name = "Kagaya Ubuyashiki",
            faction = "Corps",
            rank = "Support",
            category = TcgCategory.SUPPORT,
            frameType = TcgFrameType.CORPS_WISTERIA,
            abilityName = "Corps Blessing",
            abilityEffect = "boost all Hashira",
            atk = 30,
            def = 90,
            scene = "Ubuyashiki estate, wisteria lantern",
            sceneStyle = TcgSceneStyle.UBUYASHIKI_LANTERN,
            primaryColor = Color(0xFFF5B942),
            secondaryColor = Color(0xFF7E22CE)
        ),
        TcgCard(
            id = "urokodaki",
            name = "Urokodaki",
            faction = "Corps",
            rank = "Support",
            category = TcgCategory.SUPPORT,
            frameType = TcgFrameType.CORPS_WISTERIA,
            abilityName = "Mask Discipline",
            abilityEffect = "boost Water users",
            atk = 68,
            def = 84,
            scene = "Tengu mask, misty Mt. Sagiri",
            sceneStyle = TcgSceneStyle.UROKODAKI_MASK,
            primaryColor = Color(0xFF38BDF8),
            secondaryColor = Color(0xFFDC2626)
        )
    )
}

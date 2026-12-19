package com.valsagnapps.dndapp.domain.spells

import com.valsagnapps.dndapp.domain.LandTerrain
import com.valsagnapps.dndapp.domain.Subclass

// Spells que suman las subclases del PHB 2014, por id del catálogo. Los de dominio (Cleric), juramento (Paladin) y
// círculo (Circle of the Land, según el terreno) están siempre preparados y no cuentan para el límite; la clave es el
// nivel de clase en que se ganan. Las listas ampliadas del Warlock solo agregan spells a su lista para elegir.

@Suppress("MagicNumber")
internal val ALWAYS_PREPARED_SPELLS: Map<Subclass, Map<Int, List<String>>> = mapOf(
    Subclass.KNOWLEDGE to mapOf(
        1 to listOf("COMMAND", "IDENTIFY"),
        3 to listOf("AUGURY", "SUGGESTION"),
        5 to listOf("NONDETECTION", "SPEAK_WITH_DEAD"),
        7 to listOf("ARCANE_EYE", "CONFUSION"),
        9 to listOf("LEGEND_LORE", "SCRYING"),
    ),
    Subclass.LIFE to mapOf(
        1 to listOf("BLESS", "CURE_WOUNDS"),
        3 to listOf("LESSER_RESTORATION", "SPIRITUAL_WEAPON"),
        5 to listOf("BEACON_OF_HOPE", "REVIVIFY"),
        7 to listOf("DEATH_WARD", "GUARDIAN_OF_FAITH"),
        9 to listOf("MASS_CURE_WOUNDS", "RAISE_DEAD"),
    ),
    Subclass.LIGHT to mapOf(
        1 to listOf("BURNING_HANDS", "FAERIE_FIRE"),
        3 to listOf("FLAMING_SPHERE", "SCORCHING_RAY"),
        5 to listOf("DAYLIGHT", "FIREBALL"),
        7 to listOf("GUARDIAN_OF_FAITH", "WALL_OF_FIRE"),
        9 to listOf("FLAME_STRIKE", "SCRYING"),
    ),
    Subclass.NATURE to mapOf(
        1 to listOf("ANIMAL_FRIENDSHIP", "SPEAK_WITH_ANIMALS"),
        3 to listOf("BARKSKIN", "SPIKE_GROWTH"),
        5 to listOf("PLANT_GROWTH", "WIND_WALL"),
        7 to listOf("DOMINATE_BEAST", "GRASPING_VINE"),
        9 to listOf("INSECT_PLAGUE", "TREE_STRIDE"),
    ),
    Subclass.TEMPEST to mapOf(
        1 to listOf("FOG_CLOUD", "THUNDERWAVE"),
        3 to listOf("GUST_OF_WIND", "SHATTER"),
        5 to listOf("CALL_LIGHTNING", "SLEET_STORM"),
        7 to listOf("CONTROL_WATER", "ICE_STORM"),
        9 to listOf("DESTRUCTIVE_WAVE", "INSECT_PLAGUE"),
    ),
    Subclass.TRICKERY to mapOf(
        1 to listOf("CHARM_PERSON", "DISGUISE_SELF"),
        3 to listOf("MIRROR_IMAGE", "PASS_WITHOUT_TRACE"),
        5 to listOf("BLINK", "DISPEL_MAGIC"),
        7 to listOf("DIMENSION_DOOR", "POLYMORPH"),
        9 to listOf("DOMINATE_PERSON", "MODIFY_MEMORY"),
    ),
    Subclass.WAR to mapOf(
        1 to listOf("DIVINE_FAVOR", "SHIELD_OF_FAITH"),
        3 to listOf("MAGIC_WEAPON", "SPIRITUAL_WEAPON"),
        5 to listOf("CRUSADERS_MANTLE", "SPIRIT_GUARDIANS"),
        7 to listOf("FREEDOM_OF_MOVEMENT", "STONESKIN"),
        9 to listOf("FLAME_STRIKE", "HOLD_MONSTER"),
    ),
    Subclass.DEVOTION to mapOf(
        3 to listOf("PROTECTION_FROM_EVIL_AND_GOOD", "SANCTUARY"),
        5 to listOf("LESSER_RESTORATION", "ZONE_OF_TRUTH"),
        9 to listOf("BEACON_OF_HOPE", "DISPEL_MAGIC"),
        13 to listOf("FREEDOM_OF_MOVEMENT", "GUARDIAN_OF_FAITH"),
        17 to listOf("COMMUNE", "FLAME_STRIKE"),
    ),
    Subclass.ANCIENTS to mapOf(
        3 to listOf("ENSNARING_STRIKE", "SPEAK_WITH_ANIMALS"),
        5 to listOf("MISTY_STEP", "MOONBEAM"),
        9 to listOf("PLANT_GROWTH", "PROTECTION_FROM_ENERGY"),
        13 to listOf("ICE_STORM", "STONESKIN"),
        17 to listOf("COMMUNE_WITH_NATURE", "TREE_STRIDE"),
    ),
    Subclass.VENGEANCE to mapOf(
        3 to listOf("BANE", "HUNTERS_MARK"),
        5 to listOf("HOLD_PERSON", "MISTY_STEP"),
        9 to listOf("HASTE", "PROTECTION_FROM_ENERGY"),
        13 to listOf("BANISHMENT", "DIMENSION_DOOR"),
        17 to listOf("HOLD_MONSTER", "SCRYING"),
    ),
)

@Suppress("MagicNumber")
internal val CIRCLE_SPELLS: Map<LandTerrain, Map<Int, List<String>>> = mapOf(
    LandTerrain.ARCTIC to mapOf(
        3 to listOf("HOLD_PERSON", "SPIKE_GROWTH"),
        5 to listOf("SLEET_STORM", "SLOW"),
        7 to listOf("FREEDOM_OF_MOVEMENT", "ICE_STORM"),
        9 to listOf("COMMUNE_WITH_NATURE", "CONE_OF_COLD"),
    ),
    LandTerrain.COAST to mapOf(
        3 to listOf("MIRROR_IMAGE", "MISTY_STEP"),
        5 to listOf("WATER_BREATHING", "WATER_WALK"),
        7 to listOf("CONTROL_WATER", "FREEDOM_OF_MOVEMENT"),
        9 to listOf("CONJURE_ELEMENTAL", "SCRYING"),
    ),
    LandTerrain.DESERT to mapOf(
        3 to listOf("BLUR", "SILENCE"),
        5 to listOf("CREATE_FOOD_AND_WATER", "PROTECTION_FROM_ENERGY"),
        7 to listOf("BLIGHT", "HALLUCINATORY_TERRAIN"),
        9 to listOf("INSECT_PLAGUE", "WALL_OF_STONE"),
    ),
    LandTerrain.FOREST to mapOf(
        3 to listOf("BARKSKIN", "SPIDER_CLIMB"),
        5 to listOf("CALL_LIGHTNING", "PLANT_GROWTH"),
        7 to listOf("DIVINATION", "FREEDOM_OF_MOVEMENT"),
        9 to listOf("COMMUNE_WITH_NATURE", "TREE_STRIDE"),
    ),
    LandTerrain.GRASSLAND to mapOf(
        3 to listOf("INVISIBILITY", "PASS_WITHOUT_TRACE"),
        5 to listOf("DAYLIGHT", "HASTE"),
        7 to listOf("DIVINATION", "FREEDOM_OF_MOVEMENT"),
        9 to listOf("DREAM", "INSECT_PLAGUE"),
    ),
    LandTerrain.MOUNTAIN to mapOf(
        3 to listOf("SPIDER_CLIMB", "SPIKE_GROWTH"),
        5 to listOf("LIGHTNING_BOLT", "MELD_INTO_STONE"),
        7 to listOf("STONE_SHAPE", "STONESKIN"),
        9 to listOf("PASSWALL", "WALL_OF_STONE"),
    ),
    LandTerrain.SWAMP to mapOf(
        3 to listOf("DARKNESS", "ACID_ARROW"),
        5 to listOf("WATER_WALK", "STINKING_CLOUD"),
        7 to listOf("FREEDOM_OF_MOVEMENT", "LOCATE_CREATURE"),
        9 to listOf("INSECT_PLAGUE", "SCRYING"),
    ),
    LandTerrain.UNDERDARK to mapOf(
        3 to listOf("SPIDER_CLIMB", "WEB"),
        5 to listOf("GASEOUS_FORM", "STINKING_CLOUD"),
        7 to listOf("GREATER_INVISIBILITY", "STONE_SHAPE"),
        9 to listOf("CLOUDKILL", "INSECT_PLAGUE"),
    ),
)

// Expanded Spell List de cada patrón: se pueden elegir como spells de Warlock, de nivel 1 a 5.
internal val EXPANDED_SPELLS: Map<Subclass, List<String>> = mapOf(
    Subclass.ARCHFEY to listOf(
        "FAERIE_FIRE", "SLEEP", "CALM_EMOTIONS", "PHANTASMAL_FORCE", "BLINK", "PLANT_GROWTH",
        "DOMINATE_BEAST", "GREATER_INVISIBILITY", "DOMINATE_PERSON", "SEEMING",
    ),
    Subclass.FIEND to listOf(
        "BURNING_HANDS", "COMMAND", "BLINDNESS_DEAFNESS", "SCORCHING_RAY", "FIREBALL", "STINKING_CLOUD",
        "FIRE_SHIELD", "WALL_OF_FIRE", "FLAME_STRIKE", "HALLOW",
    ),
    Subclass.GREAT_OLD_ONE to listOf(
        "DISSONANT_WHISPERS", "HIDEOUS_LAUGHTER", "DETECT_THOUGHTS", "PHANTASMAL_FORCE", "CLAIRVOYANCE", "SENDING",
        "DOMINATE_BEAST", "BLACK_TENTACLES", "DOMINATE_PERSON", "TELEKINESIS",
    ),
)

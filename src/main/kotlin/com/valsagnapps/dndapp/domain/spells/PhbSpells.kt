package com.valsagnapps.dndapp.domain.spells

import com.valsagnapps.dndapp.domain.CastingTime
import com.valsagnapps.dndapp.domain.CastingTimeUnit
import com.valsagnapps.dndapp.domain.CharacterClass.BARD
import com.valsagnapps.dndapp.domain.CharacterClass.CLERIC
import com.valsagnapps.dndapp.domain.CharacterClass.DRUID
import com.valsagnapps.dndapp.domain.CharacterClass.PALADIN
import com.valsagnapps.dndapp.domain.CharacterClass.RANGER
import com.valsagnapps.dndapp.domain.CharacterClass.SORCERER
import com.valsagnapps.dndapp.domain.CharacterClass.WARLOCK
import com.valsagnapps.dndapp.domain.CharacterClass.WIZARD
import com.valsagnapps.dndapp.domain.Spell
import com.valsagnapps.dndapp.domain.SpellComponent.MATERIAL
import com.valsagnapps.dndapp.domain.SpellComponent.SOMATIC
import com.valsagnapps.dndapp.domain.SpellComponent.VERBAL
import com.valsagnapps.dndapp.domain.SpellSchool

// Spells del PHB 2014 que no son SRD (42): mecánica completa y un resumen propio, nunca el texto del libro. Cargados a
// mano: revisar contra el PHB si algo no cierra.
internal val PHB_SPELLS = listOf(
    Spell(
        id = "BLADE_WARD",
        name = "Blade Ward",
        level = 0,
        school = SpellSchool.ABJURATION,
        classes = listOf(BARD, SORCERER, WARLOCK, WIZARD),
        castingTime = CastingTime(1, CastingTimeUnit.ACTION),
        range = "Self",
        components = listOf(VERBAL, SOMATIC),
        duration = "1 round",
        summary =
        "Until the end of your next turn, you have resistance to bludgeoning, piercing, and slashing damage from " +
            "weapon attacks.",
    ),
    Spell(
        id = "FRIENDS",
        name = "Friends",
        level = 0,
        school = SpellSchool.ENCHANTMENT,
        classes = listOf(BARD, SORCERER, WARLOCK, WIZARD),
        castingTime = CastingTime(1, CastingTimeUnit.ACTION),
        range = "Self",
        components = listOf(SOMATIC, MATERIAL),
        material = "A small amount of makeup applied to the face.",
        duration = "Up to 1 minute",
        concentration = true,
        summary =
        "Advantage on Charisma checks against one creature that isn't hostile toward you. When the spell ends, the " +
            "creature realizes you used magic on it and may become hostile.",
    ),
    Spell(
        id = "THORN_WHIP",
        name = "Thorn Whip",
        level = 0,
        school = SpellSchool.TRANSMUTATION,
        classes = listOf(DRUID),
        castingTime = CastingTime(1, CastingTimeUnit.ACTION),
        range = "30 feet",
        components = listOf(VERBAL, SOMATIC, MATERIAL),
        material = "The stem of a plant with thorns.",
        duration = "Instantaneous",
        summary =
        "Melee spell attack against a creature in range: 1d6 piercing, and if it is Large or smaller you pull it up " +
            "to 10 feet closer. The damage grows to 2d6 at 5th level, 3d6 at 11th and 4d6 at 17th.",
    ),
    Spell(
        id = "ARMOR_OF_AGATHYS",
        name = "Armor of Agathys",
        level = 1,
        school = SpellSchool.ABJURATION,
        classes = listOf(WARLOCK),
        castingTime = CastingTime(1, CastingTimeUnit.ACTION),
        range = "Self",
        components = listOf(VERBAL, SOMATIC, MATERIAL),
        material = "A cup of water.",
        duration = "1 hour",
        summary =
        "You gain 5 temporary hit points. While you have them, a creature that hits you with a melee attack takes 5 " +
            "cold damage. With a higher slot, both increase by 5 per slot level above 1st.",
    ),
    Spell(
        id = "ARMS_OF_HADAR",
        name = "Arms of Hadar",
        level = 1,
        school = SpellSchool.CONJURATION,
        classes = listOf(WARLOCK),
        castingTime = CastingTime(1, CastingTimeUnit.ACTION),
        range = "Self (10-foot radius)",
        components = listOf(VERBAL, SOMATIC),
        duration = "Instantaneous",
        summary =
        "Each creature within 10 feet makes a Strength save: on a failure, 2d6 necrotic damage and it can't take " +
            "reactions until its next turn; on a success, half damage only. +1d6 per slot level above 1st.",
    ),
    Spell(
        id = "CHROMATIC_ORB",
        name = "Chromatic Orb",
        level = 1,
        school = SpellSchool.EVOCATION,
        classes = listOf(SORCERER, WIZARD),
        castingTime = CastingTime(1, CastingTimeUnit.ACTION),
        range = "90 feet",
        components = listOf(VERBAL, SOMATIC, MATERIAL),
        material = "A diamond worth at least 50 gp.",
        duration = "Instantaneous",
        summary =
        "Ranged spell attack: 3d8 damage of the type you choose (acid, cold, fire, lightning, poison or thunder). " +
            "+1d8 per slot level above 1st.",
    ),
    Spell(
        id = "COMPELLED_DUEL",
        name = "Compelled Duel",
        level = 1,
        school = SpellSchool.ENCHANTMENT,
        classes = listOf(PALADIN),
        castingTime = CastingTime(1, CastingTimeUnit.BONUS_ACTION),
        range = "30 feet",
        components = listOf(VERBAL),
        duration = "Up to 1 minute",
        concentration = true,
        summary =
        "A creature makes a Wisdom save or has disadvantage on attacks against anyone but you, and must succeed on a " +
            "Wisdom save to move more than 30 feet away from you. Ends if you attack or target another hostile " +
            "creature, an ally damages it, or you end a turn more than 30 feet away.",
    ),
    Spell(
        id = "DISSONANT_WHISPERS",
        name = "Dissonant Whispers",
        level = 1,
        school = SpellSchool.ENCHANTMENT,
        classes = listOf(BARD),
        castingTime = CastingTime(1, CastingTimeUnit.ACTION),
        range = "60 feet",
        components = listOf(VERBAL),
        duration = "Instantaneous",
        summary =
        "A creature that can hear you makes a Wisdom save: on a failure, 3d6 psychic damage and it must use its " +
            "reaction to move as far away from you as it can; on a success, half damage only. +1d6 per slot level " +
            "above 1st.",
    ),
    Spell(
        id = "ENSNARING_STRIKE",
        name = "Ensnaring Strike",
        level = 1,
        school = SpellSchool.CONJURATION,
        classes = listOf(RANGER),
        castingTime = CastingTime(1, CastingTimeUnit.BONUS_ACTION),
        range = "Self",
        components = listOf(VERBAL),
        duration = "Up to 1 minute",
        concentration = true,
        summary =
        "The next creature you hit with a weapon attack makes a Strength save (advantage if Large or larger) or is " +
            "restrained by thorny vines, taking 1d6 piercing damage at the start of each of its turns. It or a " +
            "creature touching it can use an action to make a Strength check against your DC to break free. +1d6 per " +
            "slot level above 1st.",
    ),
    Spell(
        id = "HAIL_OF_THORNS",
        name = "Hail of Thorns",
        level = 1,
        school = SpellSchool.CONJURATION,
        classes = listOf(RANGER),
        castingTime = CastingTime(1, CastingTimeUnit.BONUS_ACTION),
        range = "Self",
        components = listOf(VERBAL),
        duration = "Up to 1 minute",
        concentration = true,
        summary =
        "The next time you hit with a ranged weapon attack, the target and each creature within 5 feet of it make a " +
            "Dexterity save: 1d10 piercing damage, half on a success. +1d10 per slot level above 1st (up to 6d10).",
    ),
    Spell(
        id = "HEX",
        name = "Hex",
        level = 1,
        school = SpellSchool.ENCHANTMENT,
        classes = listOf(WARLOCK),
        castingTime = CastingTime(1, CastingTimeUnit.BONUS_ACTION),
        range = "90 feet",
        components = listOf(VERBAL, SOMATIC, MATERIAL),
        material = "The petrified eye of a newt.",
        duration = "Up to 1 hour",
        concentration = true,
        summary =
        "Curse a creature: your attacks deal it an extra 1d6 necrotic damage on a hit, and it has disadvantage on " +
            "checks with an ability you choose. If it drops to 0 hit points, you can move the curse to a new " +
            "creature as a bonus action. With a 3rd or 4th-level slot it lasts up to 8 hours; with a 5th or higher, " +
            "up to 24 hours.",
    ),
    Spell(
        id = "RAY_OF_SICKNESS",
        name = "Ray of Sickness",
        level = 1,
        school = SpellSchool.NECROMANCY,
        classes = listOf(SORCERER, WIZARD),
        castingTime = CastingTime(1, CastingTimeUnit.ACTION),
        range = "60 feet",
        components = listOf(VERBAL, SOMATIC),
        duration = "Instantaneous",
        summary =
        "Ranged spell attack: 2d8 poison damage, and the target makes a Constitution save or is poisoned until the " +
            "end of your next turn. +1d8 per slot level above 1st.",
    ),
    Spell(
        id = "SEARING_SMITE",
        name = "Searing Smite",
        level = 1,
        school = SpellSchool.EVOCATION,
        classes = listOf(PALADIN),
        castingTime = CastingTime(1, CastingTimeUnit.BONUS_ACTION),
        range = "Self",
        components = listOf(VERBAL),
        duration = "Up to 1 minute",
        concentration = true,
        summary =
        "Your next melee weapon hit deals an extra 1d6 fire damage and sets the target ablaze: at the start of each " +
            "of its turns it makes a Constitution save or takes 1d6 fire damage, ending the spell on a success. An " +
            "action douses the flames. +1d6 to the initial damage per slot level above 1st.",
    ),
    Spell(
        id = "THUNDEROUS_SMITE",
        name = "Thunderous Smite",
        level = 1,
        school = SpellSchool.EVOCATION,
        classes = listOf(PALADIN),
        castingTime = CastingTime(1, CastingTimeUnit.BONUS_ACTION),
        range = "Self",
        components = listOf(VERBAL),
        duration = "Up to 1 minute",
        concentration = true,
        summary =
        "Your next melee weapon hit deals an extra 2d6 thunder damage, audible within 300 feet, and the target makes " +
            "a Strength save or is pushed 10 feet away and knocked prone.",
    ),
    Spell(
        id = "WITCH_BOLT",
        name = "Witch Bolt",
        level = 1,
        school = SpellSchool.EVOCATION,
        classes = listOf(SORCERER, WARLOCK, WIZARD),
        castingTime = CastingTime(1, CastingTimeUnit.ACTION),
        range = "30 feet",
        components = listOf(VERBAL, SOMATIC, MATERIAL),
        material = "A twig from a tree that has been struck by lightning.",
        duration = "Up to 1 minute",
        concentration = true,
        summary =
        "Ranged spell attack: 1d12 lightning damage. On each of your later turns you can use your action to deal " +
            "1d12 lightning damage to the target automatically. Ends if you use your action for anything else or the " +
            "target goes out of range or behind total cover. +1d12 to the initial damage per slot level above 1st.",
    ),
    Spell(
        id = "WRATHFUL_SMITE",
        name = "Wrathful Smite",
        level = 1,
        school = SpellSchool.EVOCATION,
        classes = listOf(PALADIN),
        castingTime = CastingTime(1, CastingTimeUnit.BONUS_ACTION),
        range = "Self",
        components = listOf(VERBAL),
        duration = "Up to 1 minute",
        concentration = true,
        summary =
        "Your next melee weapon hit deals an extra 1d6 psychic damage, and the target makes a Wisdom save or is " +
            "frightened of you until the spell ends. It can use an action to make a Wisdom check against your DC to " +
            "end it.",
    ),
    Spell(
        id = "BEAST_SENSE",
        name = "Beast Sense",
        level = 2,
        school = SpellSchool.DIVINATION,
        classes = listOf(DRUID, RANGER),
        castingTime = CastingTime(1, CastingTimeUnit.ACTION),
        range = "Touch",
        components = listOf(SOMATIC),
        duration = "Up to 1 hour",
        concentration = true,
        ritual = true,
        summary =
        "Touch a willing beast. For the duration, you can use your action to see and hear through its senses, and " +
            "again to return to your own; meanwhile you are blind and deaf to your own surroundings.",
    ),
    Spell(
        id = "CLOUD_OF_DAGGERS",
        name = "Cloud of Daggers",
        level = 2,
        school = SpellSchool.CONJURATION,
        classes = listOf(BARD, SORCERER, WARLOCK, WIZARD),
        castingTime = CastingTime(1, CastingTimeUnit.ACTION),
        range = "60 feet",
        components = listOf(VERBAL, SOMATIC, MATERIAL),
        material = "A sliver of glass.",
        duration = "Up to 1 minute",
        concentration = true,
        summary =
        "Spinning daggers fill a 5-foot cube. A creature takes 4d4 slashing damage when it enters it for the first " +
            "time on a turn or starts its turn there. +2d4 per slot level above 2nd.",
    ),
    Spell(
        id = "CORDON_OF_ARROWS",
        name = "Cordon of Arrows",
        level = 2,
        school = SpellSchool.TRANSMUTATION,
        classes = listOf(RANGER),
        castingTime = CastingTime(1, CastingTimeUnit.ACTION),
        range = "5 feet",
        components = listOf(VERBAL, SOMATIC, MATERIAL),
        material = "Four or more arrows or bolts.",
        duration = "8 hours",
        summary =
        "Plant four pieces of ammunition. When a creature other than you comes within 30 feet of them for the first " +
            "time on a turn or ends its turn there, one flies at it: Dexterity save or 1d6 piercing damage, and that " +
            "piece is destroyed. You can choose creatures it ignores. Two more pieces per slot level above 2nd.",
    ),
    Spell(
        id = "CROWN_OF_MADNESS",
        name = "Crown of Madness",
        level = 2,
        school = SpellSchool.ENCHANTMENT,
        classes = listOf(BARD, SORCERER, WARLOCK, WIZARD),
        castingTime = CastingTime(1, CastingTimeUnit.ACTION),
        range = "120 feet",
        components = listOf(VERBAL, SOMATIC),
        duration = "Up to 1 minute",
        concentration = true,
        summary =
        "A humanoid makes a Wisdom save or is charmed: at the start of each of its turns, before moving, it must " +
            "make a melee attack against a creature you choose, if it can. You must use your action each turn to " +
            "keep the spell; it repeats the save at the end of each of its turns.",
    ),
    Spell(
        id = "PHANTASMAL_FORCE",
        name = "Phantasmal Force",
        level = 2,
        school = SpellSchool.ILLUSION,
        classes = listOf(BARD, SORCERER, WIZARD),
        castingTime = CastingTime(1, CastingTimeUnit.ACTION),
        range = "60 feet",
        components = listOf(VERBAL, SOMATIC, MATERIAL),
        material = "A bit of fleece.",
        duration = "Up to 1 minute",
        concentration = true,
        summary =
        "A creature makes an Intelligence save or perceives an illusory object, creature or phenomenon of your " +
            "choice, no larger than a 10-foot cube, that only it sees and rationalizes as real. The illusion can " +
            "deal it 1d6 psychic damage per turn if it is in or next to it. It can use an action to make an " +
            "Investigation check against your DC to see through it.",
    ),
    Spell(
        id = "AURA_OF_VITALITY",
        name = "Aura of Vitality",
        level = 3,
        school = SpellSchool.EVOCATION,
        classes = listOf(PALADIN),
        castingTime = CastingTime(1, CastingTimeUnit.ACTION),
        range = "Self (30-foot radius)",
        components = listOf(VERBAL),
        duration = "Up to 1 minute",
        concentration = true,
        summary =
        "Healing energy radiates 30 feet from you. Until the spell ends, as a bonus action on each of your turns you " +
            "can make one creature in the aura (you included) regain 2d6 hit points.",
    ),
    Spell(
        id = "BLINDING_SMITE",
        name = "Blinding Smite",
        level = 3,
        school = SpellSchool.EVOCATION,
        classes = listOf(PALADIN),
        castingTime = CastingTime(1, CastingTimeUnit.BONUS_ACTION),
        range = "Self",
        components = listOf(VERBAL),
        duration = "Up to 1 minute",
        concentration = true,
        summary =
        "Your next melee weapon hit deals an extra 3d8 radiant damage, and the target makes a Constitution save or " +
            "is blinded until the spell ends. It repeats the save at the end of each of its turns.",
    ),
    Spell(
        id = "CONJURE_BARRAGE",
        name = "Conjure Barrage",
        level = 3,
        school = SpellSchool.CONJURATION,
        classes = listOf(RANGER),
        castingTime = CastingTime(1, CastingTimeUnit.ACTION),
        range = "Self (60-foot cone)",
        components = listOf(VERBAL, SOMATIC, MATERIAL),
        material = "One piece of ammunition or a thrown weapon.",
        duration = "Instantaneous",
        summary =
        "Throw a weapon or fire ammunition to make copies rain in a 60-foot cone: each creature in it makes a " +
            "Dexterity save, taking 3d8 damage of the weapon's type, half on a success.",
    ),
    Spell(
        id = "CRUSADERS_MANTLE",
        name = "Crusader's Mantle",
        level = 3,
        school = SpellSchool.EVOCATION,
        classes = listOf(PALADIN),
        castingTime = CastingTime(1, CastingTimeUnit.ACTION),
        range = "Self (30-foot radius)",
        components = listOf(VERBAL),
        duration = "Up to 1 minute",
        concentration = true,
        summary =
        "Each creature that isn't hostile to you within 30 feet (you included) deals an extra 1d4 radiant damage " +
            "when it hits with a weapon attack.",
    ),
    Spell(
        id = "ELEMENTAL_WEAPON",
        name = "Elemental Weapon",
        level = 3,
        school = SpellSchool.TRANSMUTATION,
        classes = listOf(PALADIN),
        castingTime = CastingTime(1, CastingTimeUnit.ACTION),
        range = "Touch",
        components = listOf(VERBAL, SOMATIC),
        duration = "Up to 1 hour",
        concentration = true,
        summary =
        "A nonmagical weapon becomes magic: +1 to attack rolls and an extra 1d4 damage of a type you choose (acid, " +
            "cold, fire, lightning or thunder). With a 5th or 6th-level slot, +2 and 2d4; with a 7th or higher, +3 " +
            "and 3d4.",
    ),
    Spell(
        id = "FEIGN_DEATH",
        name = "Feign Death",
        level = 3,
        school = SpellSchool.NECROMANCY,
        classes = listOf(BARD, CLERIC, DRUID, WIZARD),
        castingTime = CastingTime(1, CastingTimeUnit.ACTION),
        range = "Touch",
        components = listOf(VERBAL, SOMATIC, MATERIAL),
        material = "A pinch of graveyard dirt.",
        duration = "1 hour",
        ritual = true,
        summary =
        "A willing creature appears dead to all inspection. It is blinded and incapacitated with speed 0, has " +
            "resistance to all damage but psychic, and any disease or poison affecting it is suspended until the " +
            "spell ends. You can end it as an action.",
    ),
    Spell(
        id = "HUNGER_OF_HADAR",
        name = "Hunger of Hadar",
        level = 3,
        school = SpellSchool.CONJURATION,
        classes = listOf(WARLOCK),
        castingTime = CastingTime(1, CastingTimeUnit.ACTION),
        range = "150 feet",
        components = listOf(VERBAL, SOMATIC, MATERIAL),
        material = "A pickled octopus tentacle.",
        duration = "Up to 1 minute",
        concentration = true,
        summary =
        "A 20-foot-radius sphere of magical darkness: difficult terrain, and creatures in it are blinded. A creature " +
            "starting its turn there takes 2d6 cold damage; one ending its turn there makes a Dexterity save or " +
            "takes 2d6 acid damage.",
    ),
    Spell(
        id = "LIGHTNING_ARROW",
        name = "Lightning Arrow",
        level = 3,
        school = SpellSchool.TRANSMUTATION,
        classes = listOf(RANGER),
        castingTime = CastingTime(1, CastingTimeUnit.BONUS_ACTION),
        range = "Self",
        components = listOf(VERBAL, SOMATIC),
        duration = "Up to 1 minute",
        concentration = true,
        summary =
        "Your next ranged weapon attack turns into lightning: 4d8 lightning damage instead of the weapon's on a hit, " +
            "half on a miss. Then each creature within 10 feet of the target makes a Dexterity save, taking 2d8 " +
            "lightning damage, half on a success. +1d8 to both per slot level above 3rd.",
    ),
    Spell(
        id = "AURA_OF_LIFE",
        name = "Aura of Life",
        level = 4,
        school = SpellSchool.ABJURATION,
        classes = listOf(PALADIN),
        castingTime = CastingTime(1, CastingTimeUnit.ACTION),
        range = "Self (30-foot radius)",
        components = listOf(VERBAL),
        duration = "Up to 10 minutes",
        concentration = true,
        summary =
        "Each creature that isn't hostile to you within 30 feet (you included) has resistance to necrotic damage and " +
            "its hit point maximum can't be reduced. One that starts its turn there with 0 hit points regains 1 hit " +
            "point.",
    ),
    Spell(
        id = "AURA_OF_PURITY",
        name = "Aura of Purity",
        level = 4,
        school = SpellSchool.ABJURATION,
        classes = listOf(PALADIN),
        castingTime = CastingTime(1, CastingTimeUnit.ACTION),
        range = "Self (30-foot radius)",
        components = listOf(VERBAL),
        duration = "Up to 10 minutes",
        concentration = true,
        summary =
        "Each creature that isn't hostile to you within 30 feet (you included) can't become diseased, has resistance " +
            "to poison damage, and has advantage on saves against being blinded, charmed, deafened, frightened, " +
            "paralyzed, poisoned or stunned.",
    ),
    Spell(
        id = "GRASPING_VINE",
        name = "Grasping Vine",
        level = 4,
        school = SpellSchool.CONJURATION,
        classes = listOf(DRUID, RANGER),
        castingTime = CastingTime(1, CastingTimeUnit.BONUS_ACTION),
        range = "30 feet",
        components = listOf(VERBAL, SOMATIC),
        duration = "Up to 1 minute",
        concentration = true,
        summary =
        "A vine sprouts in an unoccupied space you can see. When you cast it and as a bonus action on later turns, " +
            "it lashes at a creature within 30 feet of it: Dexterity save or it is pulled 20 feet toward the vine.",
    ),
    Spell(
        id = "STAGGERING_SMITE",
        name = "Staggering Smite",
        level = 4,
        school = SpellSchool.EVOCATION,
        classes = listOf(PALADIN),
        castingTime = CastingTime(1, CastingTimeUnit.BONUS_ACTION),
        range = "Self",
        components = listOf(VERBAL),
        duration = "Up to 1 minute",
        concentration = true,
        summary =
        "Your next melee weapon hit deals an extra 4d6 psychic damage, and the target makes a Wisdom save or has " +
            "disadvantage on attack rolls and ability checks and can't take reactions until the end of its next turn.",
    ),
    Spell(
        id = "BANISHING_SMITE",
        name = "Banishing Smite",
        level = 5,
        school = SpellSchool.ABJURATION,
        classes = listOf(PALADIN, WARLOCK),
        castingTime = CastingTime(1, CastingTimeUnit.BONUS_ACTION),
        range = "Self",
        components = listOf(VERBAL),
        duration = "Up to 1 minute",
        concentration = true,
        summary =
        "Your next weapon hit deals an extra 5d10 force damage. If that leaves the target with 50 hit points or " +
            "fewer, it is banished: to its home plane if it's from another one, or to a harmless demiplane until the " +
            "spell ends.",
    ),
    Spell(
        id = "CIRCLE_OF_POWER",
        name = "Circle of Power",
        level = 5,
        school = SpellSchool.ABJURATION,
        classes = listOf(PALADIN),
        castingTime = CastingTime(1, CastingTimeUnit.ACTION),
        range = "Self (30-foot radius)",
        components = listOf(VERBAL),
        duration = "Up to 10 minutes",
        concentration = true,
        summary =
        "Each friendly creature within 30 feet (you included) has advantage on saves against spells and other " +
            "magical effects, and takes no damage instead of half when it succeeds on a save that halves the damage.",
    ),
    Spell(
        id = "CONJURE_VOLLEY",
        name = "Conjure Volley",
        level = 5,
        school = SpellSchool.CONJURATION,
        classes = listOf(RANGER),
        castingTime = CastingTime(1, CastingTimeUnit.ACTION),
        range = "150 feet",
        components = listOf(VERBAL, SOMATIC, MATERIAL),
        material = "One piece of ammunition or one thrown weapon.",
        duration = "Instantaneous",
        summary =
        "Fire ammunition or throw a weapon to make copies rain in a 40-foot-radius, 20-foot-high cylinder: each " +
            "creature in it makes a Dexterity save, taking 8d8 damage of the weapon's type, half on a success.",
    ),
    Spell(
        id = "DESTRUCTIVE_WAVE",
        name = "Destructive Wave",
        level = 5,
        school = SpellSchool.EVOCATION,
        classes = listOf(PALADIN),
        castingTime = CastingTime(1, CastingTimeUnit.ACTION),
        range = "Self (30-foot radius)",
        components = listOf(VERBAL),
        duration = "Instantaneous",
        summary =
        "Creatures you choose within 30 feet make a Constitution save: on a failure, 5d6 thunder damage plus 5d6 " +
            "radiant or necrotic damage (your choice) and knocked prone; on a success, half damage and not prone.",
    ),
    Spell(
        id = "SWIFT_QUIVER",
        name = "Swift Quiver",
        level = 5,
        school = SpellSchool.TRANSMUTATION,
        classes = listOf(RANGER),
        castingTime = CastingTime(1, CastingTimeUnit.BONUS_ACTION),
        range = "Touch",
        components = listOf(VERBAL, SOMATIC, MATERIAL),
        material = "A quiver containing at least one piece of ammunition.",
        duration = "Up to 1 minute",
        concentration = true,
        summary =
        "The quiver you touch produces endless nonmagical ammunition. On each of your turns until the spell ends, " +
            "you can use a bonus action to make two attacks with a weapon that uses ammunition from it.",
    ),
    Spell(
        id = "ARCANE_GATE",
        name = "Arcane Gate",
        level = 6,
        school = SpellSchool.CONJURATION,
        classes = listOf(SORCERER, WARLOCK, WIZARD),
        castingTime = CastingTime(1, CastingTimeUnit.ACTION),
        range = "500 feet",
        components = listOf(VERBAL, SOMATIC),
        duration = "Up to 10 minutes",
        concentration = true,
        summary =
        "Create two linked portals, 10-foot circles, one within 10 feet of you and the other within range. Entering " +
            "one exits from the other. As a bonus action you can turn them so their open sides face another way.",
    ),
    Spell(
        id = "TELEPATHY",
        name = "Telepathy",
        level = 8,
        school = SpellSchool.EVOCATION,
        classes = listOf(WIZARD),
        castingTime = CastingTime(1, CastingTimeUnit.ACTION),
        range = "Unlimited",
        components = listOf(VERBAL, SOMATIC, MATERIAL),
        material = "A pair of linked silver rings.",
        duration = "24 hours",
        summary =
        "Link your mind with a willing creature you are familiar with, on the same plane. Until the spell ends you " +
            "can share words, images, sounds and other sensory messages instantly, even if you don't share a " +
            "language.",
    ),
    Spell(
        id = "TSUNAMI",
        name = "Tsunami",
        level = 8,
        school = SpellSchool.CONJURATION,
        classes = listOf(DRUID),
        castingTime = CastingTime(1, CastingTimeUnit.MINUTE),
        range = "Sight",
        components = listOf(VERBAL, SOMATIC),
        duration = "Up to 6 rounds",
        concentration = true,
        summary =
        "A wall of water up to 300 feet long, 300 feet high and 50 feet thick appears. Each creature in it makes a " +
            "Strength save, taking 6d10 bludgeoning damage, half on a success. At the start of each of your turns it " +
            "moves 50 feet away from you, losing 50 feet of height and 1d10 of damage, and hits the creatures in its " +
            "way again.",
    ),
    Spell(
        id = "POWER_WORD_HEAL",
        name = "Power Word Heal",
        level = 9,
        school = SpellSchool.EVOCATION,
        classes = listOf(BARD),
        castingTime = CastingTime(1, CastingTimeUnit.ACTION),
        range = "Touch",
        components = listOf(VERBAL, SOMATIC),
        duration = "Instantaneous",
        summary =
        "A creature you touch regains all its hit points and stops being charmed, frightened, paralyzed or stunned. " +
            "If it is prone, it can use its reaction to stand up.",
    ),
)

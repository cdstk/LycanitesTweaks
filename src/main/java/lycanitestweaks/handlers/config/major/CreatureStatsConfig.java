package lycanitestweaks.handlers.config.major;

import fermiumbooter.annotations.MixinConfig;
import lycanitestweaks.LycanitesTweaks;
import net.minecraftforge.common.config.Config;

@MixinConfig(name = LycanitesTweaks.MODID)
public class CreatureStatsConfig {

    @Config.Comment({
            "Nerfs the infinite ceiling of certain abilities when used against Bosses.",
            "Abilities scale off the damage stat but do not check final damage dealt.",
            "The nerf will cap the scaling to the Boss Damage Limits.",
            "Affected:",
            "\tChupacabra 50% damage stat to healing per attack",
            "\tDarkling 200% damage stat to healing per 2 seconds",
            "\tEnt 100% damage stat to healing per attack",
            "\tShade effectAmplifier x 25% damage stat to healing per buff attack, normally disabled",
            "\tShambler 50% damage stat to healing per attack",
            "\tTreant 100% damage stat to healing per attack",
            "\tVorach 50% damage stat to healing per attack"
    })
    @Config.Name("Nerf Melee Ability Infinite Ceiling")
    @Config.RequiresMcRestart
    @MixinConfig.MixinToggle(defaultValue = false, lateMixin = "mixins.lycanitestweaks.feature.nerfmeleeability.json")
    public boolean nerfMeleeAbilities = false;

    @Config.Comment("Apply the Vanilla Damage Attribute to Projectile attacks of Lycanites mobs.\n" +
            "This will cause Strength/Weakness Potions, held weapons, and other modifiers to affect ranged damage.\n" +
            "This will also swap the Imperfect Summoning Minion stat penalty from reduced fire rate to reduced damage.")
    @Config.Name("Apply Damage Attribute to Projectiles")
    @Config.RequiresMcRestart
    @MixinConfig.MixinToggle(defaultValue = true, lateMixin = "mixins.lycanitestweaks.feature.projectileusesdmgattr.json")
    public boolean applyDamageAttributeToRanged = true;

    @Config.Comment("Rahovart/Asmodeus mechanic based minions match the boss' levels")
    @Config.Name("Minion Level Matches Host - Boss Mechanics")
    @Config.RequiresMcRestart
    @MixinConfig.MixinToggle(defaultValue = true, lateMixin = "mixins.lycanitestweaks.feature.mechanicminionlevelmatch.json")
    public boolean levelMatchMinionsHostMethod = true;

    @Config.Comment("Summon minion goal matches levels (AI Goal/Most Mobs). Amalgalich minions use this.")
    @Config.Name("Minion Level Matches Host - Entity Summon Goal")
    @Config.RequiresMcRestart
    @MixinConfig.MixinToggle(defaultValue = true, lateMixin = "mixins.lycanitestweaks.feature.aigoalminionlevelmatch.json")
    public boolean levelMatchMinionsGoal = true;

    public static final String REPLACE_DUNGEON_BOSS = "Spawned As Boss Tagged Uses Rare Stats";
    @Config.Comment("Grant all lycanites tagged as SpawnedAsBoss the Rare variant stat multipliers instead of the Common/Uncommon.\n" +
            "This will automatically attempt to rebalance Dungeon Bosses that try to load default configs.\n" +
            "Default Lycanites distributes Bosses between level 10-250. This will result in 10 levels per config dungeonLevel, between 20-50.\n" +
            "This will also enable non persistent peaceful category (Chupa and Pinky) SpawnedAsBoss mobs to despawn naturally.")
    @Config.Name(REPLACE_DUNGEON_BOSS)
    @Config.RequiresMcRestart
    @MixinConfig.MixinToggle(defaultValue = true, lateMixin = "mixins.lycanitestweaks.feature.spawnedasbossrareboost.json")
    public boolean spawnedAsBossRareBoost = true;

    @Config.Comment("Grant all lycanites tagged as SpawnedAsBoss the Boss Damage Limit mechanic.\n" +
            "This is part of providing consistency across Dungeon Bosses as only Rare Variants had this mechanic.\n" +
            "Vanilla Lycanites does not use this tag outside of Dungeons.\n" +
            "There are some cases where this is intentionally overridden, such Enhanced Asmodeus' Astaroths")
    @Config.Name("Spawned As Boss Tagged Uses Boss Damage Limit")
    @Config.RequiresMcRestart
    @MixinConfig.MixinToggle(defaultValue = true, lateMixin = "mixins.lycanitestweaks.feature.nbtbossdamagelimit.json")
    public boolean spawnedAsBossDamageLimit = true;

    @Config.Comment("Vanilla Lycanites does not use the various \"Altar Stat Multiplier\" config settings, this will enable them.\n" +
            "LycanitesTweaks provides the Challenge Soul Summoning Staff and SpawnedAsBoss loot as reasons increase the difficulty.\n" +
            "Recommended to have \"Sync Missing Properties\" patch enabled to sync stats to Client.")
    @Config.Name("Altar Mini Boss Config Bonus Stats")
    @Config.RequiresMcRestart
    @MixinConfig.MixinToggle(defaultValue = false, lateMixin = "mixins.lycanitestweaks.feature.altarminibossconfigbonus.json")
    public boolean altarMiniBossConfigBonus = false;

    @Config.Comment("Only apply the Bonus Stats if a Diamond or Emerald Soulkey is used.")
    @Config.Name("Altar Mini Boss Config Bonus Stats - Diamond and Emerald Key")
    public boolean altarMiniBossBonusUncommon = true;

    @Config.Comment("Whether Altar Mini Bosses should be tagged with the SpawnedAsBoss NBT to interact with LycanitesTweaks features.\n" +
            "Unlike Dungeon Bosses, this tag is not used for correcting boss stat balance and is mostly used for Loot Table checks.")
    @Config.Name("Altar Mini Boss SpawnedAsBoss NBT Tag")
    @Config.RequiresMcRestart
    @MixinConfig.MixinToggle(defaultValue = false, lateMixin = "mixins.lycanitestweaks.feature.altarminibossnbtboss.json")
    public boolean altarMiniBossSpawnedAsBoss = false;

    @Config.Comment("Only apply the SpawnedAsBoss NBT if a Diamond or Emerald Soulkey is used.")
    @Config.Name("Altar Mini Boss SpawnedAsBoss NBT Tag - Diamond and Emerald Key")
    public boolean altarMiniNBTBossUncommon = true;

    @Config.Comment("Try to store naturally spawned SpawnedAsBoss entities in an Encounter Crystal.\n" +
            "Used as a way to both hide the boss bar and indicate a Boss entity.")
    @Config.Name("Spawned As Boss Tagged Natural Spawns - Encounter Crystal")
    public boolean spawnedAsBossNaturalSpawnCrystal = true;

    public static final String SPAWNED_AS_BOSS_NATURAL_CHANCE = "Spawned As Boss Tagged Natural Spawns - Chance";
    @Config.Comment("Option to allow SpawnedAsBoss tagged mobs to naturally spawn, intended to simulate the random Rare Variant experience for every mob.")
    @Config.Name("Spawned As Boss Tagged Natural Spawns - Chance")
    @Config.RangeDouble(min = 0, max = 1)
    public float spawnedAsBossNaturalSpawnChance = 0.0045F;

    @Config.Comment({
            "Minimum Light Level condition using Lycanites builtin check",
            "\t-1 - Any Light Level",
            "\t0 - Light Level 0",
            "\t1 - Light Level 7",
            "\t2 - Light Level 14",
            "\t3 - Light Level 15"
    })
    @Config.Name("Spawned As Boss Tagged Natural Spawns - Minimum Light Level")
    public byte spawnedAsBossNaturalMinimumLight = 1;

    public static final String SPAWNED_AS_BOSS_NAMES_COUNT = "Spawned As Boss Tagged Natural Spawns - Random Names";
    @Config.Comment("Server side count of the langkey \"creature.spawnedasboss.prefix.n\", which is used to add a prefix to boss names.")
    @Config.Name("Spawned As Boss Tagged Natural Spawns - Random Names")
    @Config.RequiresMcRestart
    @Config.RangeInt(min = 0)
    public int spawnedAsBossNaturalSpawnNames = 8;

    @Config.Comment("Sever side control of whether red boss bars should be hidden for non persistent SpawnedAsBoss mobs.\n" +
            "This is similar to the vanilla Lycanites option to hide Rare Variant green boss bars.")
    @Config.Name("Spawned As Boss Tagged Natural Spawns - Hide Boss Bar")
    @MixinConfig.MixinToggle(defaultValue = false, lateMixin = "mixins.lycanitestweaks.feature.spawnedasbosshideinfo.json")
    public boolean spawnedAsBossNaturalSpawnHideInfo = false;

    @Config.Comment("Lazy option to force dungeon configs to follow the Rare variant stat rebalancing.\n" +
            "This will IGNORE dungeon configs and logs anytime it does so.\n" +
            "It is recommended to set \"loadDefault\" to \"true\" or change manually.")
    @Config.Name("Override Dungeon Boss Config Level")
    @Config.RequiresMcRestart
    @MixinConfig.MixinToggle(defaultValue = false, lateMixin = "mixins.lycanitestweaks.feature.overridedungeonbosslevel.json")
    public boolean overrideDungeonBossLevels = false;

    @Config.Comment("Value of Boss level based on config dungeonLevel. Default Lycanites distributes Bosses between level 10-250.")
    @Config.Name("Override Dungeon Boss Config Level - Level Per Floor")
    public int dungeonBossLevelPerFloor = 2;

    @Config.Comment("Dependency for usings caps on bonus stats per level. Does not affect variant/NBT bonuses.")
    @Config.Name("0. Cap Specific Stats")
    @Config.RequiresMcRestart
    @MixinConfig.MixinToggle(defaultValue = true, lateMixin = "mixins.lycanitestweaks.featurecreaturestatbonuscap.json")
    public boolean capSpecificStats = true;

    @Config.Comment({
            "Ratios of max bonus per stat",
            "Available Stats",
            "\thealth",
            "\tdefense",
            "\tarmor",
            "\tspeed",
            "\tdamage",
            "\tattackSpeed",
            "\trangedSpeed",
            "\teffectDuration",
            "\teffectAmplifier",
            "\tpierce",
            "\tsight"
    })
    @Config.Name("0. Specific Stat Ratio Caps")
    public String[] specificStatsCaps = {
            "speed, 3.0",
            "attackSpeed, 3.0",
            "rangedSpeed, 3.0",
            "effectDuration, 5.0",
            "pierce, 3.0"
    };

    @Config.Comment("List of elements whose Buffs will have capped level scaling. In vanilla Lycanites, Wisps are the only mobs who apply buffs.\n" +
            "Soulgazers providing buffs when used on tamed pets check this.\n" +
            "Format: [elementName, maxScaleLevel]\n" +
            "\telementName - Name of the element to limit, must be all lowercase\n" +
            "\tmaxScaleLevel - Final Level before duration and amplifier stop increasing")
    @Config.Name("0.b Elements' Buffs Level Limit")
    public String[] elementsLevelLimitedBuffs = {
            "arbour, 15",
            "earth, 15"
    };

    @Config.Comment("List of elements that are blacklisted from applying their buffs. In vanilla Lycanites, Wisps are the only mobs who apply buffs.\n" +
            "Soulgazers providing buffs when used on tamed pets check this.\n" +
            "Buffs that have no functions and textures should be blacklisted.\n" +
            "Format: [elementName]")
    @Config.Name("0.b Elements' Buffs - Blacklisted Elements")
    public String[] elementsBuffsBlacklist = {
            "frost",
            "lava",
            "lightning",
            "poison",
            "arcane",
            "fae",
            "order"
    };

    @Config.Comment("List of elements whose Debuffs will have capped level scaling.\n" +
            "Format:[elementName, maxScaleLevel]\n" +
            "\telementName - Name of the element to limit, must be all lowercase\n" +
            "\tmaxScaleLevel - Final Level before duration and amplifier stop increasing")
    @Config.Name("0.b Elements' Debuffs Level Limit")
    public String[] elementsLevelLimitedDebuffs = {
            "arcane, 15",
            "chaos, 15",
            "lightning, 15",
            "phase, 15"
    };

    /*
     * 	EffectAuraGoal - Amalgalich Auto Decay, Archvile Demon Buffs
     * 	barghest - Leap weight
     * 	cockatrice - Mount Ability paralysis, aphagia
     *  eechetik - Auto plauge
     * 	quetzodracl - Pickup Drop weight
     * 	raiko - Pickup Drop weight
     * 	shade - Auto fear
     * 	strider - Pickup water breathing, penetration
     * 	warg - Auto paralysis
     */
    @Config.Comment("List of various Lycanites that apply effects and toggle-able level scaling cap.\n" +
            "Format:[thing, maxScaleLevel, enable]\n" +
            "\tthing - Do not change from defaults\n" +
            "\tmaxScaleLevel - Final Level before duration and amplifier stop increasing\n" +
            "\tenable - 'true' Will use the level limit")
    @Config.Name("0.b Misc Effects Level Limit")
    public String[] effectsLevelLimited = {
            "barghest, 15, false",
            "cockatrice, 15, true",
            "eechetik, 15, false",
            "quetzodracl, 15, false",
            "raiko, 15, false",
            "shade, 15, true",
            "strider, 15, false",
            "warg, 15, true",
            "EffectAuraGoal, 15, true"
    };

    @Config.Comment({
            "Simple conversion of each point of an Attribute beyond it's maximum into one point of Absorption.",
            "Temporary solution for wanting some benefit from stats beyond Vanilla/default limits, such as Armor's max of 30 points.",
            "Mobs with additional Absorption will be called \"AMPLIFIED\"."
    })
    @Config.Name("0.c Over Max Stats Absorption")
    public boolean overMaxStatAbsorption = true;

    @Config.Comment("Dependency for toggles. Only affects per level bonus, does not modify variant or nbt bonuses.")
    @Config.Name("1. Swap Health & Damage Per Level Bonus")
    @Config.RequiresMcRestart
    @MixinConfig.MixinToggle(defaultValue = true, lateMixin = "mixins.lycanitestweaks.featureswapdamagehealthscale.json")
    public boolean swapHealthDamageLevelBonus = true;

    @Config.Comment("Any Hostile Minions, such as those of the main bosses and rare variants")
    @Config.Name("1.a Hostile Minions")
    public boolean swapHealthDamageHostileMinion = true;

    @Config.Comment("Rahovart, Asmodeus, and Amalgalich")
    @Config.Name("1.a Main Bosses")
    public boolean swapHealthDamageMainBoss = true;

    @Config.Comment("Anything tagged with SpawnedAsBoss such as Dungeon Bosses")
    @Config.Name("1.a Tagged Boss")
    public boolean swapHealthDamageSpawnedAsBoss = true;

    @Config.Comment("Any Tamed Mobs. Intended for all players' mobs to feel more impactful but still trade 1 for 1.")
    @Config.Name("1.a Tamed Mobs")
    public boolean swapHealthDamageTamed = false;

    @Config.Comment("Dependency for modifying. Only affects per level bonus, does not modify variant or nbt bonuses.")
    @Config.Name("2. Modify Total Boss Health Per Level Bonus")
    @Config.RequiresMcRestart
    @MixinConfig.MixinToggle(defaultValue = true, lateMixin = "mixins.lycanitestweaks.featurebossbonushealthmodifier.json")
    public boolean bossLowerHealthScale = true;

    /*
        There are three categories that may overlap but all use the BOSS_DAMAGE_LIMIT mechanic
        1. Always Bosses (Boss Group)
        2. Spawned As Bosses (NBT Boss, Never by vanilla Lycanites)
        3. Rare Variants (Natural Boss)

        Lower Health Bonus Options exists so BOSS_DAMAGE_LIMIT does not create mobs with insane time to kill

        A natural rare variant can have different stat modifiers from a SpawnedAsBoss version,
        LycanitesTweaks turns all altar bosses in SpawnedAsBoss mobs for example
     */

    @Config.Comment("Rahovart, Asmodeus, and Amalgalich. Intended to balance the Boss Damage Limit.")
    @Config.Name("2.a Main Boss Total Ratio")
    @Config.RangeDouble(min = 0)
    public double bossHealthBonusRatio = 0.5D;

    @Config.Comment("Anything tagged with SpawnedAsBoss such as Dungeon Bosses. Intended to balance when the Boss Damage Limit is applied.")
    @Config.Name("2.a Tagged Boss Excluding Rare Total Ratio")
    @Config.RangeDouble(min = 0)
    public double spawnedAsBossHealthBonusRatio = 0.5D;

    @Config.Comment("Intended when Dungeon Bosses only have the Boss Damage Limit when Rare.")
    @Config.Name("2.a Tagged Boss Exclusively Rare Total Ratio")
    @Config.RangeDouble(min = 0)
    public double spawnedAsBossRareHealthBonusRatio = 0.5D;

    @Config.Comment({
            "Automatically scale the Boss DPS Limit with all Max Health changes",
            "\tFor balance when certain mods use huge bonuses, such as Infernal Mob's common +100% cases",
            "Should not be used with \"Boss DPS Limit Scale With Modifiers (Vanilla)\" from the Integration Config",
            "Compared to the mentioned, this always scale no matter the source of Max HP changes."
    })
    @Config.Name("Boss DPS Limit Scale With Max HP")
    @Config.RequiresMcRestart
    @MixinConfig.MixinToggle(defaultValue = true, lateMixin = "mixins.lycanitestweaks.feature.bossdpslimitmaxhp.json")
    public boolean bossDPSLimitScaleMaxHP = true;

    @Config.Comment("Dependency for toggles. Vanilla Lycanites erroneously allowed Soulbounds via oversight.")
    @Config.Name("Variant/NBT Stat Bonus Receivers")
    @Config.RequiresMcRestart
    @MixinConfig.MixinToggle(defaultValue = true, lateMixin = "mixins.lycanitestweaks.featurealltamedvariantstats.json")
    public boolean variantStatReceivers = true;

    @Config.Comment("Any mob summoned via staff or pedestal. Used as a reward for rank 2 knowledge with the imperfect summoning rework.")
    @Config.Name("Stat Bonus Receivers - Player Summoned Minions")
    public boolean variantStatsSummoned = true;

    @Config.Comment("Any mob given a Soulstone or from one")
    @Config.Name("Stat Bonus Receivers - Soulbounded Pets")
    public boolean variantStatsSoulbound = false;

    @Config.Comment("Any mob tamed with treats")
    @Config.Name("Stat Bonus Receivers - Tamed With Treats")
    public boolean variantStatsTamed = true;

    @Config.Comment("List of potion resource locations that Lycanites bosses will be fully immune to")
    @Config.Name("Potion Immunities - Bosses")
    public String[] bossEffectsBlacklist = {
            "lycanitestweaks:consumed",
            "lycanitestweaks:voided",
            "srparasites:coth"
    };

    @Config.Comment("List of potion resource locations that Lycanites minions of players and bosses will be fully immune to")
    @Config.Name("Potion Immunities - Minions")
    public String[] minionEffectsBlacklist = {
            "srparasites:coth"
    };
}

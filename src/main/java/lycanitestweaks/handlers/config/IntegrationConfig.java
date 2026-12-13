package lycanitestweaks.handlers.config;

import fermiumbooter.annotations.MixinConfig;
import lycanitestweaks.LycanitesTweaks;
import lycanitestweaks.compat.ModLoadedUtil;
import net.minecraftforge.common.config.Config;

@MixinConfig(name = LycanitesTweaks.MODID)
public class IntegrationConfig {

    public static final String REMOVE_DUPLICATE_MIXINS = "0. Remove Duplicate Mixins";
    @Config.Comment("Mods such as RLMixins, Fermium Mixins, and Eagle Mixins contains copies of ones used in LycanitesTweaks.\n" +
            "This toggle will disable them and Fermium Booter will log \"mixin removal\".")
    @Config.Name(REMOVE_DUPLICATE_MIXINS)
    public boolean removeDuplicateMixins = true;

    @Config.Comment({
            "Automatically scale the Boss DPS Limit with Op1 and Op2 Max Health Attribute Multipliers",
            "\tFor balance when certain mods use huge bonuses, such as Infernal Mob's common +100% cases",
            "\tMax Health from levels will not affect the DPS Limit",
            "Should not be used together with \"Boss DPS Limit Scale With Max HP\" in the Creature Stats Config",
            "Compared to the mentioned, this will not apply to Max HP provided by Mob Levels"
    })
    @Config.Name("Boss DPS Limit Scale With Modifiers (Vanilla)")
    @Config.RequiresMcRestart
    @MixinConfig.MixinToggle(defaultValue = false, lateMixin = "mixins.lycanitestweaks.feature.bossdpslimithpscale.json")
    public boolean bossDPSLimitScaleModifiers = false;

    @Config.Comment({
            "Integration to go along with the \"Apply Bow Enchantments to Charges\" Creature Interact option.",
            "Requires the mentioned Creature Interact config option to be enabled"
    })
    @Config.Name("Apply SME Enchantments to Charge Projectiles (SoManyEnchantments)")
    @Config.RequiresMcRestart
    public boolean smeBowEnchantmentsToCharges = true;

    @Config.Comment("The Butchering Enchantment will affect Lycanites animals")
    @Config.Name("Butchering Lycanites Animals (SoManyEnchantments)")
    @Config.RequiresMcRestart
    @MixinConfig.CompatHandling(modid = ModLoadedUtil.SME_MODID, desired = true, warnIngame = false, reason = "Requires mod to properly function")
    @MixinConfig.MixinToggle(lateMixin = "mixins.lycanitestweaks.sme.butchering.json", defaultValue = true)
    public boolean smeButcheringLycanites = true;

    @Config.Comment("Allows Soulgazers to be worn as a bauble. Includes keybinds to enable auto/right clicks.")
    @Config.Name("Soulgazer Bauble (BaublesAPI)")
    @Config.RequiresMcRestart
    @MixinConfig.CompatHandling(modid = ModLoadedUtil.BAUBLES_MODID, desired = true, warnIngame = false, reason = "Requires mod to properly function")
    @MixinConfig.MixinToggle(lateMixin = "mixins.lycanitestweaks.baubles.soulgazer.json", defaultValue = true)
    public boolean soulgazerBauble = true;

    @Config.Comment("A flat bonus to Spirit and Summoning Focus Recharge when worn as a Bauble")
    @Config.Name("Soulgazer Bauble Bonus Spirit/Focus Recharge")
    public int soulgazerBaubleBonusRecharge = 2;

    @Config.Comment("If true, Soulgazers will only be equippable into the charm slot. Else any slot can be used.")
    @Config.Name("Soulgazer Bauble Charm")
    public boolean soulgazerBaubleCharm = true;

    @Config.Comment("Sets Ender Pearls as the repair material")
    @Config.Name("Soulgazer Bauble Ender Pearl Reforge")
    public boolean soulgazerBaubleRepairMaterial = true;

    @Config.Comment("Adds \"lycanitestweaks:bloodmoon\" as a Spawner JSON type for Condition and Trigger fields.\n" +
            "The Condition can be used with any existing Spawner Trigger, checked after the trigger fires.\n + " +
            "The Trigger functions like the \"world\" Trigger, except ticks during an active Bloodmoon.")
    @Config.Name("Bloodmoon Spawner Condition and Trigger (Bloodmoon)")
    @Config.RequiresMcRestart
    @MixinConfig.CompatHandling(modid = ModLoadedUtil.BLOODMOON_MODID, desired = true, warnIngame = false, reason = "Requires mod to properly function")
    @MixinConfig.MixinToggle(lateMixin = "mixins.lycanitestweaks.bloodmoon.json", defaultValue = true)
    public boolean enableBloodmoonCompat = true;

    public static final String REPLACE_BLOODMOON_SPAWNERS_NORMAL = "Bloodmoon Spawner JSON Basic Examples";
    @Config.Comment("Load default replacement JSONs for \"sky\", \"skyhigh\", \"water\" and \"waterfloor\" spawners, adding a 4x faster spawning trigger during Bloodmoons.\n" +
            "This will NOT ignore biome conditions and spawned mobs will NOT respect the Bloodmoon config for vanishing at Dawn.")
    @Config.Name(REPLACE_BLOODMOON_SPAWNERS_NORMAL)
    @Config.RequiresMcRestart
    public boolean bloodmoonSpawnerNormal = true;

    public static final String ADD_BLOODMOON_SPAWNERS_RARE = "Bloodmoon Spawner JSON Rare Examples";
    @Config.Comment("Load a 25% chance 3000 tick cycling Bloodmoon spawner for one random Rare Variant mob per Bloodmoon.\n" +
            "Additionally loads a spawner that is similar to \"Darkness\", but only active in the sky to discourage flying during a Bloodmoon.\n" +
            "This will ignore biome conditions and spawned mobs will NOT respect the Bloodmoon config for vanishing at Dawn, instead despawning after 5 minutes.")
    @Config.Name(ADD_BLOODMOON_SPAWNERS_RARE)
    @Config.RequiresMcRestart
    public boolean bloodmoonSpawnerRare = true;

    @Config.Comment("ClaimIt addon to cover some cases where specific area protection checks are needed, such as denying Altars in Claims.")
    @Config.Name("ClaimIt Compat (ClaimIt API)")
    @Config.RequiresMcRestart
    @MixinConfig.CompatHandling(modid = ModLoadedUtil.CLAIMIT_MODID, desired = true, warnIngame = false, reason = "Requires mod to properly function")
    @MixinConfig.MixinToggle(lateMixin = "mixins.lycanitestweaks.claimit.json", defaultValue = true)
    public boolean enableClaimItCompat = true;

    @Config.Comment("Adds Distinct Damage Descriptions information to Beastiary")
    @Config.Name("DDD Beastiary Info (Distinct Damage Descriptions)")
    @Config.RequiresMcRestart
    @MixinConfig.CompatHandling(modid = ModLoadedUtil.DDD_MODID, desired = true, warnIngame = false, reason = "Requires mod to properly function")
    @MixinConfig.MixinToggle(lateMixin = "mixins.lycanitestweaks.featureclientbeastiaryddd.json", defaultValue = true)
    public boolean beastiaryGUIDDD = true;

    @Config.Comment({
            "Allows Lycanites entity melee attacks to use First Aid's AABB check for melee body part targeting.",
            "First Aid only checks for EntityMob and usage of vanilla's AttackMeleeGoal, which Lycanites entities fails both conditions.",
            "Mob Height and Height Positions will be considered instead of First Aid defaulting to a random body part chosen.",
            "Taller Lycanites will more likely hit the head while shorter will hit the feet first."
    })
    @Config.Name("First Aid Lycanites Melee Fix (First Aid)")
    @Config.RequiresMcRestart
    @MixinConfig.CompatHandling(modid = ModLoadedUtil.FIRSTAID_MODID, desired = true, warnIngame = false, reason = "Requires mod to properly function")
    @MixinConfig.MixinToggle(lateMixin = "mixins.lycanitestweaks.firstaid.melee.json", defaultValue = true)
    public boolean firstAidMeleeFix = true;

    public static final String ADD_INF_SPAWNER = "I&F Copper and Lightning JSON Spawner (Ice and Fire)";
    @Config.Comment("Load a 1% chance 6400 tick cycling rain+storm spawner for 'iceandfire:lightningdragon'.\n" +
            "This will try to spawn a copper armored stage 5 dragon for any Ice and Fire version that uses this mobId.\n" +
            "Provides example of usage of \"lycanitestweaks:setNBT\" and \"lycanitestweaks:doInitialSpawn\".")
    @Config.Name(ADD_INF_SPAWNER)
    @Config.RequiresMcRestart
    public boolean infLightingDragonSpawner = true;

    @Config.Comment("This allows using some additional actions and rules in InControl specifically for Lycanites Mobs.\n" +
            "New Actions: \"lycanites_addlevel\", \"lycanites_addlevelrandmin\", \"lycanites_setlevel\", \"lycanites_setsubspecies\", \"lycanites_setvariant\", \"lycanites_setspawnedasboss\", \"lycanites_setbossdamagelimit\"\n" +
            "All actions can only be used in spawn.json.\n" +
            "New Rules: \"lycanites_minlevel\", \"lycanites_maxlevel\", \"lycanites_issubspecies\", \"lycanites_isminion\", \"lycanites_isuncommon\", \"lycanites_israre\", \"lycanites_isspawnedasboss\"\n" +
            "All rules can be used in any incontrol json.\n" +
            "Optifine entity constructor caching will cause duplicate actions to fire on the same entity, \"lycanites_addlevel\" is vulnerable if another mod isn't patching Optifine's behavior.")
    @Config.Name("In Control Compat - Add Actions and Rules")
    @MixinConfig.CompatHandling(modid = ModLoadedUtil.INCONTROL_MODID, modName = "InControl", desired = true, warnIngame = false, reason = "Requires mod to properly function")
    @MixinConfig.MixinToggle(lateMixin = "mixins.lycanitestweaks.incontrol.json", defaultValue = true)
    @Config.RequiresMcRestart
    public boolean enableInControlCompat = true;

    @Config.Comment("Allows love arrows breeding to apply on Lycanites animals")
    @Config.Name("Love Arrow Fix (Switch-Bow)")
    @Config.RequiresMcRestart
    @MixinConfig.CompatHandling(modid = ModLoadedUtil.SWITCHBOW_MODID, desired = true, warnIngame = false, reason = "Requires mod to properly function")
    @MixinConfig.MixinToggle(lateMixin = "mixins.lycanitestweaks.switchboxlovearrowfix.json", defaultValue = true)
    public boolean switchbowLoveArrowFix = true;

    @Config.Comment({
            "Potion Effects provided from eating Lycanites Foods will not contribute to the Potion Sickness total.",
            "    The trait is lost if replaced with a higher amplifier or longer duration.",
            "Intended to encourage usage of the foods that provide less useful potion effects."
    })
    @Config.Name("Potion Core Lycanites Foods Do Not Trigger Potion Sickness")
    @Config.RequiresMcRestart
    @MixinConfig.CompatHandling(modid = ModLoadedUtil.POTIONCORE_MODID, desired = true, warnIngame = false, reason = "Requires mod to properly function")
    @MixinConfig.MixinToggle(lateMixin = "mixins.lycanitestweaks.potioncore.lycafoodnosickness.json", defaultValue = true)
    public boolean potionCoreFoodNoSickness = true;

    @Config.Comment({
            "Potion Effects provided from friendly Lycanites Auras will not contribute to the Potion Sickness total.",
            "    The trait is lost if replaced with a higher amplifier or longer duration.",
            "Intended as QoL to remove penalizing being near a pet or riding a tame."
    })
    @Config.Name("Potion Core Lycanites Friendly Auras Do Not Trigger Potion Sickness")
    @Config.RequiresMcRestart
    @MixinConfig.CompatHandling(modid = ModLoadedUtil.POTIONCORE_MODID, desired = true, warnIngame = false, reason = "Requires mod to properly function")
    @MixinConfig.MixinToggle(lateMixin = "mixins.lycanitestweaks.potioncore.lycaauranosickness.json", defaultValue = true)
    public boolean potionCoreAuraNoSickness = true;

    @Config.Comment("Fix Potion Core forcibly overwriting BaseCreatureEntity motionY")
    @Config.Name("Potion Core Jump Fix (Potion Core)")
    @Config.RequiresMcRestart
    @MixinConfig.CompatHandling(modid = ModLoadedUtil.POTIONCORE_MODID, desired = true, warnIngame = false, reason = "Requires mod to properly function")
    @MixinConfig.MixinToggle(lateMixin = "mixins.lycanitestweaks.potioncorejumpfix.json", defaultValue = true)
    public boolean potionCoreJumpFix = true;

    @Config.Comment("Whether to affect all mobs - otherwise only LycanitesMobs entities are affected")
    @Config.Name("Potion Core Jump Fix - All Mobs")
    public boolean fixAllMobsPotionCoreJump = true;

    // Non issue imo, interaction too specific
    @Config.Comment("Whether applying Potion Core's True Shot Potion Effect will be swapped to Strength for Lycanites entities.\n" +
            "For balance when using the \"Apply Damage Attribute to Projectiles\" Creature Stats option.")
    @Config.Name("Potion Core Swap True Shot (Potion Core)")
    @Config.RequiresMcRestart
    public boolean potionCoreSwapTrueShot = false;

    // Non issue imo, interaction too specific
    @Config.Comment("Ignore the application of Potion Core's custom Projectile Damage Attribute for Lycanites entities.\n" +
            "Not the preferred balance of the \"Apply Damage Attribute to Projectiles\" Creature Stats option.")
    @Config.Name("Potion Core Ignore Projectiles Damage Attribute (Potion Core)")
    @Config.RequiresMcRestart
    @MixinConfig.CompatHandling(modid = ModLoadedUtil.POTIONCORE_MODID, desired = true, warnIngame = false, reason = "Requires mod to properly function")
    @MixinConfig.MixinToggle(lateMixin = "mixins.lycanitestweaks.potioncore.ignorecustomattribute.json", defaultValue = false)
    public boolean potionCoreIgnoreProjectileAttribute = false;

    @Config.Comment("Repulsion and Weight nullifies the forced movement effects of Vortex")
    @Config.Name("Repulsion Affects Indirect Forced Movement (Champions)")
    @Config.RequiresMcRestart
    @MixinConfig.CompatHandling(modid = ModLoadedUtil.CHAMPIONS_MODID, desired = true, warnIngame = false, reason = "Requires mod to properly function")
    @MixinConfig.MixinToggle(lateMixin = "mixins.lycanitestweaks.champions.repulsion.json", defaultValue = true)
    public boolean championRepulsion = true;

    @Config.Comment("Repulsion and Weight nullifies the forced movement effects of Blastoff and Gravity")
    @Config.Name("Repulsion Affects Indirect Forced Movement (Infernal Mobs)")
    @Config.RequiresMcRestart
    @MixinConfig.CompatHandling(modid = ModLoadedUtil.INFERNALMOBS_MODID, desired = true, warnIngame = false, reason = "Requires mod to properly function")
    @MixinConfig.MixinToggle(lateMixin = "mixins.lycanitestweaks.infernalmobs.repulsion.json", defaultValue = true)
    public boolean infernalRepulsion = true;

    @Config.Comment("Repulsion nullifies the pulling effects of Arachnida and Seizer")
    @Config.Name("Repulsion Affects Abilities (Scape and Run Parasites)")
    @Config.RequiresMcRestart
    @MixinConfig.CompatHandling(modid = ModLoadedUtil.SRP_MODID, desired = true, warnIngame = false, reason = "Requires mod to properly function")
    @MixinConfig.MixinToggle(lateMixin = "mixins.lycanitestweaks.srparasites.json", defaultValue = true)
    public boolean srpRepulsion = true;

    @Config.Comment("Applies the ShieldBreak changes to the Blocking Abilities of Aegis and Zoataur.\n" +
            "Also grants Equipment with Axe parts the vanilla Shield Disable ability.")
    @Config.Name("ShieldBreak For Lycanites Blocking Abilities (ShieldBreak)")
    @Config.RequiresMcRestart
    @MixinConfig.CompatHandling(modid = ModLoadedUtil.SHIELDBREAK_MODID, desired = true, warnIngame = false, reason = "Requires mod to properly function")
    @MixinConfig.MixinToggle(lateMixin = "mixins.lycanitestweaks.shieldbreak.blockingbreak.json", defaultValue = true)
    public boolean shieldBreakLycanites = true;

    @Config.Comment("Whether the normal Blocking applies knockback, else only Parrying and Shield Breaks will knockback.")
    @Config.Name("ShieldBreak For Lycanites - Normal Block Knockback")
    public boolean shieldBreakLycanitesKnockback = true;

    @Config.Comment("Scaling for how much damage a Blocking will withstand before chance of cooldown based on defence when Blocking. (Defence*This = Damage)")
    @Config.Name("ShieldBreak For Lycanites - Damage Defence Scaling")
    public float shieldBreakDamageDefenceScaling = 1.0F;

    @Config.Comment("Append Instability to the death message if it was active when a Collision Damage Packet is fatal")
    @Config.Name("Instability Collision Damage Death Message (CollisionDamage)")
    @Config.RequiresMcRestart
    @MixinConfig.CompatHandling(modid = ModLoadedUtil.COLLISIONDAMAGE_MODID, desired = true, warnIngame = false, reason = "Requires mod to properly function")
    @MixinConfig.MixinToggle(lateMixin = "mixins.lycanitestweaks.collisiondamage.json", defaultValue = false)
    public boolean collisionDamageInstability = false;

    /*
     *
     * Temporary Mod Compatibility Mixins, things I should really make a PR for
     *
     */

    @Config.Comment("Cancels Custom Sweep and rehandle with RLCombat Sweep")
    @Config.Name("Crafted Equipment RLCombat Sweep (RLCombat)")
    @Config.RequiresMcRestart
    @MixinConfig.CompatHandling(modid = ModLoadedUtil.RLCOMBAT_MODID, desired = true, warnIngame = false, reason = "Requires mod to properly function")
    @MixinConfig.MixinToggle(lateMixin = "mixins.lycanitestweaks.rlcombat.equipmentsweep.json", defaultValue = true)
    public boolean craftedEquipmentRLCombatSweep = true;

    @Config.Comment("A lazy way to get the desired behavior. You should be using RLCombat's config and disabling this.")
    @Config.Name("Crafted Equipment Force Offhand Attack Whitelist (RLCombat)")
    @Config.RequiresMcRestart
    @MixinConfig.CompatHandling(modid = ModLoadedUtil.RLCOMBAT_MODID, targetVersionRange = "[2.2.0,)", desired = true, warnIngame = false, reason = "Requires mod to properly function")
    @MixinConfig.MixinToggle(lateMixin = "mixins.lycanitestweaks.rlcombatequipmentoffhandforce.json", defaultValue = false)
    public boolean craftedEquipmentForceRLCombatOffhand = false;

    @Config.Comment("Makes Crafted Equipment reach stat influence ReachFix attack range")
    @Config.Name("Crafted Equipment Bonus ReachFix Range (ReachFix)")
    @Config.RequiresMcRestart
    @MixinConfig.CompatHandling(modid = ModLoadedUtil.REACHFIX_MODID, desired = true, warnIngame = false, reason = "Requires mod to properly function")
    @MixinConfig.MixinToggle(lateMixin = "mixins.lycanitestweaks.equipmentreachfix.json", defaultValue = true)
    public boolean craftedEquipmentReachFix = true;
}

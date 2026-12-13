package lycanitestweaks.handlers.config.major;

import fermiumbooter.annotations.MixinConfig;
import lycanitestweaks.LycanitesTweaks;
import net.minecraftforge.common.config.Config;

@MixinConfig(name = LycanitesTweaks.MODID)
public class BossGeneralConfig {

    @Config.Comment({
            "Boss Arenas will generate on a grid spaced by their radius or width.",
            "    The summoning fire effect damage will also be disable incase players stand where it spawns",
            "    Players may sneak when using a Soulkey to use the original behavior"
    })
    @Config.Name("Arenas Generate On Grid")
    @MixinConfig.MixinToggle(defaultValue = true, lateMixin = "mixins.lycanitestweaks.feature.bossarenagrid.json")
    @Config.RequiresMcRestart
    public boolean arenaGenerateGrid = true;

    @Config.Comment({
            "Enable additional generic boss behaviors:",
            "Anti Air Retaliation, progresses Boss mechanics per hit taken",
            "    Rahovart - Sacrifices minions to power Hellfire abilities.",
            "    Asmodeus - Speeds up Astaroth minion respawn time.",
            "    Amalgalich - No Boss mechanic interaction.",
            "    If using enhanced bosses, hard to dodge attacks are added.",
            "Idle Reset, progress Boss mechanics while idle",
    })
    @Config.Name("Additional Behaviors")
    @Config.RequiresMcRestart
    public boolean bossAdditionalBehaviors = true;

    @Config.Comment("Anti Air Retaliation behavior against players who can not see the Boss when they deal damage to them.")
    @Config.Name("Additional Behaviors - Anti Wall Cheese")
    public boolean bossAttackWall = true;

    @Config.Comment({
            "Anti Air Retaliation behavior against players who are not considered grounded when they deal damage to bosses.",
            "    Designed as a more interactive alternative to the Vanilla Lycanites configurable, y position trigger anti flight measures, setting.",
            "    Set to 0 to disable, activates similarly to the Vanilla Lycanites setting."
    })
    @Config.Name("Additional Behaviors - Anti Flight Measures Position")
    public int bossAntiFlightPosY = 5;

    @Config.Comment("Chance to use Anti Air Retaliation behavior when triggered.")
    @Config.Name("Additional Behaviors - Anti Air Retaliation Chance")
    @Config.RangeDouble(min = 0, max = 1)
    @Config.SlidingOption
    public float bossAntiAirChance = 0.5F;

    @Config.Comment({
            "Idle Reset behavior when bosses uses their idle heal when detecting no players to fight",
            "    Rahovart - Rapidly activates Phase 2 and 3 Hellfire abilities, stops at Phase 1",
            "    Asmodeus - Rapidly respawns Phase 2 and 3 Astaroths, stops and despawns them at Phase 1",
            "    Amalgalich - Prepares Consumption to be used within 2 seconds of detecting a player, stops preparing at Max Health"
    })
    @Config.Name("Additional Behaviors - Idle Reset")
    public boolean bossIdleReset = true;

    @Config.Comment({
            "Split the Vanilla Lycanites config \"Boss Damage Cap\" into two independent settings:",
            "    1. Original Setting - Works how the config description describes",
            "    2. Boss DPS Cap - An existing behavior not described in the config, setting can be found here"
    })
    @Config.Name("Split Boss Boss Damage Cap")
    @MixinConfig.MixinToggle(defaultValue = false, lateMixin = "mixins.lycanitestweaks.feature.bossdpslimitsplit.json")
    @Config.RequiresMcRestart
    public boolean bossDamageCapSplit = false;

    @Config.Comment("Caps how much damage a boss can take per second. Set to 0 to disable the cap.")
    @Config.Name("Split Boss Boss Damage Cap - DPS Cap")
    public float bossDamageDPSCap = 0F;

    @Config.Comment({
            "General Bosses (Anything using DPS or Damage Caps) will have per attacker immunity frames",
            "    Multiple players and tames may focus on a boss compared to Vanilla immunity frames limited potential to the strongest individual",
            "    Vanilla Immunity Frames/Hurt Resistance is a window of opportunity that lets only the strongest attack go through"
    })
    @Config.Name("Per Entity Immunity Frames")
    @MixinConfig.MixinToggle(defaultValue = true, lateMixin = "mixins.lycanitestweaks.feature.bossperentityiframes.json")
    @Config.RequiresMcRestart
    public boolean bossPerEntityIFrames = true;
}

package lycanitestweaks.util;

import com.lycanitesmobs.api.IGroupElectric;
import com.lycanitesmobs.core.entity.BaseCreatureEntity;
import com.lycanitesmobs.core.entity.BaseProjectileEntity;
import com.lycanitesmobs.core.entity.CustomProjectileEntity;
import com.lycanitesmobs.core.entity.ExtendedPlayer;
import com.lycanitesmobs.core.entity.RapidFireProjectileEntity;
import com.lycanitesmobs.core.entity.RideableCreatureEntity;
import com.lycanitesmobs.core.entity.TameableCreatureEntity;
import com.lycanitesmobs.core.info.CreatureInfo;
import com.lycanitesmobs.core.info.CreatureManager;
import com.lycanitesmobs.core.info.ElementInfo;
import com.lycanitesmobs.core.info.Variant;
import com.lycanitesmobs.core.info.projectile.ProjectileInfo;
import com.lycanitesmobs.core.item.ChargeItem;
import com.lycanitesmobs.core.spawner.Spawner;
import com.lycanitesmobs.core.spawner.location.SpawnLocation;
import lycanitestweaks.LycanitesTweaks;
import lycanitestweaks.handlers.ForgeConfigHandler;
import lycanitestweaks.handlers.ForgeConfigProvider;
import net.minecraft.block.material.Material;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLiving;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.EnumCreatureType;
import net.minecraft.entity.ai.attributes.AttributeModifier;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemStack;
import net.minecraft.potion.PotionEffect;
import net.minecraft.util.math.AxisAlignedBB;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.EnumDifficulty;
import net.minecraft.world.IBlockAccess;
import net.minecraft.world.World;
import net.minecraft.world.WorldEntitySpawner;
import net.minecraftforge.common.BiomeDictionary;
import net.minecraftforge.common.util.EnumHelper;

import javax.annotation.Nonnull;
import javax.annotation.Nullable;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.UUID;
import java.util.function.BiPredicate;

public abstract class LycanitesEntityUtil {

    public static final String NBT_TAG_UUID = "UUID"; // To Swap "ID" [Integer] -> "UUID" [UUID] tag

    // Currently Rahovart and Ebon Cacodemon Wraith Attacks
    public static final UUID ZEROD_RANGED_SPEED = UUID.fromString("df494900-14eb-4e8a-b78d-d9278bbecd80");
    public static final UUID ZEROD_MELEE_SPEED = UUID.fromString("efeeaa4a-7f9c-424a-9d2e-707ea8e62f21");
    public static final AttributeModifier ZEROD_RANGED_SPEED_MODIFIER = new AttributeModifier(
            ZEROD_RANGED_SPEED,
            LycanitesTweaks.MODID + ":zerodRangedSpeed",
            -100,
            2
    );
    public static final AttributeModifier ZEROD_MELEE_SPEED_MODIFIER = new AttributeModifier(
            ZEROD_MELEE_SPEED,
            LycanitesTweaks.MODID + ":zerodAttackSpeed",
            -1,
            2
    );

    public static BaseProjectileEntity createProjectileFromItem(ItemStack itemStack, World world, EntityPlayer player, ChargeItem chargeItem) {
        BaseProjectileEntity projectile = chargeItem.createProjectile(itemStack, world, player);
        if (projectile == null) {
            LycanitesTweaks.LOGGER.warn("Failed to create projectile from Charge Item: {}", chargeItem.itemName);
        }
        return projectile;
    }

    public static List<BaseProjectileEntity> createProjectilesFromItem(ItemStack itemStack, World world, EntityPlayer player, ChargeItem chargeItem) {
        BaseProjectileEntity projectile = createProjectileFromItem(itemStack, world, player, chargeItem);
        switch (chargeItem.projectileInfo.getName()) {
            case "ember":
            case "primeember":
            case "blizzard":
                return createRapidFireProjectile(projectile, chargeItem.projectileInfo);
        }
        return Collections.singletonList(projectile);
    }

    public static List<BaseProjectileEntity> createRapidFireProjectile(@Nonnull BaseProjectileEntity baseProjectileEntity, @Nullable ProjectileInfo projectileInfo) {
        // Type:
        List<BaseProjectileEntity> projectiles = new ArrayList<>();
        if(projectileInfo == null && baseProjectileEntity instanceof CustomProjectileEntity) {
            projectileInfo = ((CustomProjectileEntity) baseProjectileEntity).projectileInfo;
        }
        if(projectileInfo == null) {
            return projectiles;
        }

        EntityLivingBase thrower = baseProjectileEntity.getThrower();
        if(thrower == null) {
            return projectiles;
        }

        World world = baseProjectileEntity.getEntityWorld();

        for(int i = 0 ; i < 7; i++) {
            RapidFireProjectileEntity projectileEntry = new RapidFireProjectileEntity(projectileInfo, world, thrower, 15, 3);
            projectiles.add(projectileEntry);

            switch (i) {
                case 1: projectileEntry.offsetX += 1; break;
                case 2: projectileEntry.offsetX -= 1; break;
                case 3: projectileEntry.offsetZ += 1; break;
                case 4: projectileEntry.offsetZ -= 1; break;
                case 5: projectileEntry.offsetY += 1; break;
                case 6: projectileEntry.offsetY -= 1; break;
            }
        }

        return projectiles;
    }

    // ========== Group Limit Spawn Check ==========
    /** Checks for nearby entities of this type, mobs use this so that too many don't spawn in the same area. Returns true if the mob should spawn. **/
    public static boolean checkSpawnGroupLimit(World world, BlockPos position, double checkRange, int checkCap, EnumCreatureType creatureType) {
        if(checkRange <= 0 || creatureType == null) return true;

        int mobCountLimit = (checkCap != -1) ? checkCap : creatureType.getMaxNumberOfCreature();

        // Count Entities:
        List<EntityLiving> targets = world.getEntitiesWithinAABB(EntityLiving.class, new AxisAlignedBB(position)
                        .grow(checkRange, checkRange, checkRange)
                , entityLiving -> entityLiving.isCreatureType(creatureType, true));
        return targets.size() <= mobCountLimit;
    }

    // TODO Lava Spawn Placement + BetterConfig json spawner -> SpawnPlacement builder
    // Used by Vanilla Spawner, not used by JSON or Mob Spawner
    public static final EntityLiving.SpawnPlacementType IN_WATER_REDUCED = EnumHelper.addSpawnPlacementType(LycanitesTweaks.MODID + ":IN_WATER_REDUCED", new BiPredicate<IBlockAccess, BlockPos>() {
        @Override
        public boolean test(IBlockAccess iBlockAccess, BlockPos blockPos) {
            boolean inWater = iBlockAccess.getBlockState(blockPos).getMaterial() == Material.WATER
                    && iBlockAccess.getBlockState(blockPos.down()).getMaterial() == Material.WATER
                    && !iBlockAccess.getBlockState(blockPos.up()).isNormalCube();
            boolean biomeChance = true;
            if(iBlockAccess instanceof World){
                World world = (World) iBlockAccess;
                biomeChance = BiomeDictionary.hasType(world.getBiome(blockPos), BiomeDictionary.Type.OCEAN)
                        ? world.rand.nextInt(ForgeConfigHandler.minorFeaturesConfig.waterMonsterSpawnRateOcean) == 0
                        : world.rand.nextInt(ForgeConfigHandler.minorFeaturesConfig.waterMonsterSpawnRateOther) == 0;
            }
            return inWater && biomeChance;

        }
    });

    public static final Map<String, EntityLiving.SpawnPlacementType> SKY_HIGH_SPAWN_PLACEMENTS = new HashMap<>();

    // TODO get latest moment for SpawnPlacementType + spawner json init, currently using ref to spawner and runtime values
    public static EntityLiving.SpawnPlacementType getOrCreateSkyPlacement(String name, Spawner spawner) {
        return SKY_HIGH_SPAWN_PLACEMENTS.computeIfAbsent(name,
                string -> EnumHelper.addSpawnPlacementType(string,
                        (iBlockAccess, blockPos) -> {
                    World world = iBlockAccess instanceof World ? (World) iBlockAccess : null;
                    int yMin = 0;
                    int yMax = world != null ? world.getHeight() : 256;
                    if(world != null && world.rand.nextInt(ForgeConfigHandler.minorFeaturesConfig.skyMonsterSpawnRate) != 0) return false;

                    for(SpawnLocation location : spawner.locations) {
                        if(location.yMin != -1 && yMin < location.yMin) yMin = location.yMin;
                        if(location.yMax != -1 && yMax > location.yMax) yMax = location.yMax;
                    }
                    return WorldEntitySpawner.isValidEmptySpawnBlock(iBlockAccess.getBlockState(blockPos)) && blockPos.getY() >= yMin && blockPos.getY() <= yMax;
                })
        );
    }
    public static EntityLiving.SpawnPlacementType getOrCreateSkyPlacement(String name, int yMin, int yMax) {
        return SKY_HIGH_SPAWN_PLACEMENTS.computeIfAbsent(name,
                string -> EnumHelper.addSpawnPlacementType(string,
                        (iBlockAccess, blockPos) ->
                                WorldEntitySpawner.isValidEmptySpawnBlock(iBlockAccess.getBlockState(blockPos))
                                && (yMin < 0 || blockPos.getY() >= yMin)
                                && (yMax < 0 || blockPos.getY() <= yMax))
        );
    }

    public static boolean playerPetAutoFly(TameableCreatureEntity creature) {
        EntityPlayer player = creature.getPlayerOwner();
        if(player != null && creature.isFollowing()) {
            if(player.capabilities.allowFlying && player.capabilities.isFlying) {
                return true;
            }
            else if(player.isElytraFlying()) {
                return true;
            }
            else if(player.getRidingEntity() instanceof RideableCreatureEntity && ((RideableCreatureEntity) player.getRidingEntity()).isFlying()) {
                return true;
            }
            else if(player.isRiding() && !player.getRidingEntity().onGround) {
                return true;
            }
        }
        return false;
    }

    public static boolean playerPetAutoLand(TameableCreatureEntity creature) {
        EntityPlayer player = creature.getPlayerOwner();
        if(player != null && creature.isFollowing()) {
            if(player.onGround && player.isSneaking() && !player.isRiding()) {
                return true;
            }
        }
        return false;
    }

    public static boolean playerWantsPetToFly(TameableCreatureEntity creature) {
        EntityPlayer player = creature.getPlayerOwner();
        if(player != null && creature.isFollowing()) {
            ExtendedPlayer extendedPlayer = ExtendedPlayer.getForPlayer(creature.getPlayerOwner());
            if(extendedPlayer != null && extendedPlayer.isControlActive(ExtendedPlayer.CONTROL_ID.MOUNT_ABILITY)) {
                return !player.isRiding();
            }
        }
        return false;
    }

    public static boolean playerWantsPetToLand(TameableCreatureEntity creature) {
        EntityPlayer player = creature.getPlayerOwner();
        if(player != null && creature.isFollowing()) {
            ExtendedPlayer extendedPlayer = ExtendedPlayer.getForPlayer(player);
            if(extendedPlayer != null && extendedPlayer.isControlActive(ExtendedPlayer.CONTROL_ID.MOUNT_DISMOUNT)) {
                return !player.isRiding();
            }
        }
        return false;
    }

    public static boolean shouldLevelFromStack(TameableCreatureEntity creature){
        if(creature instanceof ITameableCreatureEntity_TargetFlagMixin && !((ITameableCreatureEntity_TargetFlagMixin) creature).lycanitesTweaks$shouldInventoryLevelup()) {
            return false;
        }
        return creature.isTamed() && !creature.isTemporary && !creature.isPetType("minion");
    }

    /**
     * Based on Equipment Infusing, performs leveling if possible.
     */
    public static ItemStack attemptLevelingFromStack(TameableCreatureEntity creature, ItemStack itemStack) {
        if(itemStack == null || itemStack.isEmpty()) return itemStack;

        if (itemStack.getItem() instanceof ChargeItem) {
            if(creature.getExperience() < creature.creatureStats.getExperienceForNextLevel()) {
                if(creature.isLevelingChargeItem(itemStack)){
                    while (!itemStack.isEmpty()) {
                        creature.addExperience(creature.getExperienceFromChargeItem(itemStack));
                        itemStack.shrink(1);
                    }
                }
            }
        }
        return itemStack;
    }

    /**
     * Determines how much experience the creature needs in order to level up.
     * @return Experience required for a level up.
     */
    public static int calculateExperienceForNextLevel(int baseNumber, int level) {
        // Natural Log
        if(ForgeConfigHandler.server.chargeExpConfig.modifiedExperienceCalc){
            if(ForgeConfigHandler.server.chargeExpConfig.calcLogStart > 0
                    && level > ForgeConfigHandler.server.chargeExpConfig.calcLogStart) {
                return (int) (baseNumber * (1D + Math.round(Math.log(level) * ForgeConfigHandler.server.chargeExpConfig.calcLogMultiplier)));
            }
        }
        // Vanilla Lycanites
        return baseNumber * (1 + Math.round((level - 1) * ForgeConfigHandler.server.chargeExpConfig.calcLinearMultiplier));
    }

    /**
     * Check uses for determining legacy or intended behavior via config
     * @return Whether to apply extra multipliers such as Variant and NBT
     */
    public static boolean shouldApplyExtraMultipliers(BaseCreatureEntity creature){
        if(creature.isTamed()) {
            if(!ForgeConfigHandler.majorFeaturesConfig.creatureStatsConfig.variantStatReceivers) return false;

            if (creature.isBoundPet()) {
                if (creature.getPetEntry().getType().equals("familiar")) return false;
                return ForgeConfigHandler.majorFeaturesConfig.creatureStatsConfig.variantStatsSoulbound;
            }

            if (creature.isMinion()) return ForgeConfigHandler.majorFeaturesConfig.creatureStatsConfig.variantStatsSummoned;

            return ForgeConfigHandler.majorFeaturesConfig.creatureStatsConfig.variantStatsTamed;
        }
        return true;
    }

    /** Utility to test if a custom addition via json replacement is loaded, Assimilated Darkling **/
    public static boolean isCustomCreatureLoaded(boolean config, String creatureName, int subspeciesIndex, int variantIndex){
        if(config){
            CreatureInfo creatureInfo = CreatureManager.getInstance().getCreature(creatureName);
            if(creatureInfo == null) return false;
            if(creatureInfo.getSubspecies(subspeciesIndex).index != subspeciesIndex) return false;
            if(creatureInfo.getSubspecies(subspeciesIndex).getVariant(variantIndex).index != variantIndex) return false;
            return true;
        }
        return false;
    }

    // mfw Lycanites config for no flying mount doesn't catch mobs whose flight check considers landed state
    public static boolean isPracticallyFlying(BaseCreatureEntity entity){
        return (entity.isFlying() || entity.flySoundSpeed > 0);
    }

    public static void performElementalPotionCleanse(List<ElementInfo> elementInfos, EntityLivingBase target) {
        List<PotionEffect> removeEffects = new ArrayList<>();
        for(PotionEffect potionEffect : target.getActivePotionEffects()) {
            if(!LycanitesEntityUtil.isEffectApplicableToElements(elementInfos, potionEffect))
                removeEffects.add(potionEffect);
        }
        removeEffects.forEach(potionEffect -> target.removePotionEffect(potionEffect.getPotion()));
    }

    public static boolean isEffectApplicableToElements(List<ElementInfo> elementInfos, PotionEffect potionEffect) {
        for(ElementInfo element : elementInfos) {
            if(!element.isEffectApplicable(potionEffect)) {
                return false;
            }
        }
        return true;
    }

    public static boolean canElectrocute(EntityLivingBase entityLivingBase) {
        if(entityLivingBase instanceof IGroupElectric) {
            return false;
        }
        if(entityLivingBase instanceof BaseCreatureEntity) {
            BaseCreatureEntity creature = (BaseCreatureEntity) entityLivingBase;
            for (ElementInfo element : creature.getElements()) {
                if (element.name.equals("lightning")) {
                    return false;
                }
            }
        }
        return true;
    }

    public static double getAutoDropPickupDistance(Entity holdingEntity, Entity pickupVictim){
        // If rider is player, always use lycanites default
        if(!(holdingEntity instanceof RideableCreatureEntity && holdingEntity.getControllingPassenger() instanceof EntityPlayer)){
            if(ForgeConfigHandler.mixinPatchesConfig.fixPickupRange) {
                if (ForgeConfigHandler.mixinPatchesConfig.pickUpDistance == -1) {
                    if (holdingEntity instanceof BaseCreatureEntity) {
                        double[] pickupOffset = ((BaseCreatureEntity) holdingEntity).getPickupOffset(pickupVictim);
                        return Math.sqrt(((BaseCreatureEntity) holdingEntity).getMeleeAttackRange((EntityLivingBase) pickupVictim, 1D))
                                + Math.sqrt(pickupOffset[0] * pickupOffset[0] + pickupOffset[1] * pickupOffset[1] + pickupOffset[2] * pickupOffset[2]);
                    }
                }
                else {
                    return ForgeConfigHandler.mixinPatchesConfig.pickUpDistance;
                }
            }
        }
        return 32D;
    }

    // Extracted from com.lycanitesmobs.core.entity.BaseCreatureEntity
    /** Returns the default starting level to use. **/
    public static int getStartingLevel(EntityLivingBase entity) {
        int startingLevelMin = Math.max(1, CreatureManager.getInstance().config.startingLevelMin);
        if(CreatureManager.getInstance().config.startingLevelMax > startingLevelMin) {
            return startingLevelMin + entity.getRNG().nextInt(CreatureManager.getInstance().config.startingLevelMax - startingLevelMin);
        }
        if(CreatureManager.getInstance().config.levelPerDay > 0 && CreatureManager.getInstance().config.levelPerDayMax > 0) {
            int day = (int)Math.floor(entity.getEntityWorld().getTotalWorldTime() / 23999D);
            double levelGain = Math.min(CreatureManager.getInstance().config.levelPerDay * day, CreatureManager.getInstance().config.levelPerDayMax);
            startingLevelMin += (int)Math.floor(levelGain);
        }
        if(CreatureManager.getInstance().config.levelPerLocalDifficulty > 0) {
            double levelGain = entity.getEntityWorld().getDifficultyForLocation(entity.getPosition()).getAdditionalDifficulty();
            startingLevelMin += Math.max(0, (int)Math.floor(levelGain - 1.5D));
        }
        return startingLevelMin;
    }

    /** Attempt to get a level limited stat. **/
    public static int getEffectDurationLevelLimited(BaseCreatureEntity creature, int duration, int levelCap) {
        String statName = "EFFECT";
        double statValue = creature.creatureInfo.effectDuration;

        // Wild:
        if(shouldApplyExtraMultipliers(creature)) {
            statValue *= getDifficultyMultiplier(creature.getEntityWorld(), statName);
            statValue *= getVariantMultiplier(creature, statName);
            if(creature.extraMobBehaviour != null) {
                statValue *= creature.extraMobBehaviour.multiplierEffect;
                statValue += creature.extraMobBehaviour.boostEffect;
            }
        }

        statValue *= getLevelMultiplier(statName, creature, levelCap);

        // Going to suck when I forget to sync with the Mixin stat caps
        double ratio = ForgeConfigProvider.getStatRatioCap("effectduration");
        if(ratio >= 0) {
            statValue = Math.min(statValue, ratio * creature.creatureInfo.effectDuration * getVariantMultiplier(creature, statName));
        }
        return (int)Math.round(duration * statValue * 20);
    }

    public static int getEffectAmplifierLevelLimited(BaseCreatureEntity creature, float amplifier, int levelCap) {
        String statName = "AMPLIFIER";
        double statValue = creature.creatureInfo.effectAmplifier;

        // Wild:
        if(shouldApplyExtraMultipliers(creature)) {
            statValue *= getDifficultyMultiplier(creature.getEntityWorld(), statName);
            statValue *= getVariantMultiplier(creature, statName);
        }

        statValue *= getLevelMultiplier(statName, creature, levelCap);
        // Lycanites doesn't use amplifier scale
        return (int) Math.round(statValue);
    }

    // Extracted methods from Lycanites
    /**
     * Returns a difficulty stat multiplier for the provided stat name and the world that the entity is in.
     * @param world The world to check difficulty from.
     * @param stat The name of the stat to get the multiplier for. The entire string must be Upper Case
     * @return The stat multiplier.
     */
    public static double getDifficultyMultiplier(World world, String stat) {
        EnumDifficulty difficulty = world.getDifficulty();
        String difficultyName = "EASY";
        if(difficulty.getId() >= 3)
            difficultyName = "HARD";
        else if(difficulty == EnumDifficulty.NORMAL)
            difficultyName = "NORMAL";
        return CreatureManager.getInstance().getDifficultyMultiplier(difficultyName, stat);
    }

    /**
     * Returns a variant stat multiplier for the provided stat name and the variant that the entity is.
     * @param creature The creature to check
     * @param stat The name of the stat to get the multiplier for. The entire string must be Upper Case
     * @return The stat multiplier.
     */
    public static double getVariantMultiplier(BaseCreatureEntity creature, String stat) {
        if(creature.getVariant() != null && Variant.STAT_MULTIPLIERS.containsKey(creature.getVariant().rarity.toUpperCase(Locale.ENGLISH) + "-" + stat)) {
            return Variant.STAT_MULTIPLIERS.get(creature.getVariant().rarity.toUpperCase(Locale.ENGLISH) + "-" + stat);
        }
        return 1;
    }

    /**
     * Returns a level stat multiplier for the provided stat name and the creature's current level.
     * @param stat The name of the stat to get the multiplier for. The entire string must be Upper Case
     * @param creature The creature to check
     * @param maxLevel The max level scaling can go up to
     * @return The stat multiplier.
     */
    public static double getLevelMultiplier(String stat, BaseCreatureEntity creature, int maxLevel) {
        double statLevel = Math.max(0, Math.min(maxLevel - 1, creature.getLevel() - 1));
        return 1 + (statLevel * CreatureManager.getInstance().getLevelMultiplier(stat));
    }
}

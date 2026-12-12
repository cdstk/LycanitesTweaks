package lycanitestweaks.handlers.features.entity;

import com.lycanitesmobs.core.entity.BaseCreatureEntity;
import com.lycanitesmobs.core.entity.BaseProjectileEntity;
import com.lycanitesmobs.core.entity.creature.EntityAmalgalich;
import com.lycanitesmobs.core.entity.creature.EntityAsmodeus;
import com.lycanitesmobs.core.entity.creature.EntityAstaroth;
import com.lycanitesmobs.core.entity.creature.EntityBehemoth;
import com.lycanitesmobs.core.entity.creature.EntityBelph;
import com.lycanitesmobs.core.entity.creature.EntityRahovart;
import com.lycanitesmobs.core.info.projectile.ProjectileInfo;
import com.lycanitesmobs.core.info.projectile.ProjectileManager;
import lycanitestweaks.handlers.ForgeConfigHandler;
import lycanitestweaks.info.projectile.behaviours.InstanceBehaviourHomeOnEntity;
import lycanitestweaks.util.IBaseCreatureEntity_AnimatedGoalMixin;
import lycanitestweaks.util.ICustomProjectileEntity_InstanceModificationMixin;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.util.math.Vec3d;
import net.minecraftforge.event.entity.living.LivingDamageEvent;
import net.minecraftforge.event.entity.living.LivingHealEvent;
import net.minecraftforge.fml.common.eventhandler.EventPriority;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;

import javax.annotation.Nonnull;
import java.util.ArrayList;
import java.util.List;

public class ExtraBossMechanicHandler {

    // Expected speed values I used before but can't reference directly
    private static final float HEAVY_PROJECTILE_SPEED = 1.0F;
    private static final float DEVILSTAR_SPEED = 1.2F;
    private static final float CHAOSORB_SPEED = 0.8F;
    private static final float LICHFIRE_SPEED = 0.1F;

    public static class HurtResistance {
        public int hurtResistantTime;
        public float lastDamage;

        public HurtResistance(int hurtResistantTime, float lastDamage) {
            this.hurtResistantTime = hurtResistantTime;
            this.lastDamage = lastDamage;
        }

        public void tick() {
            if(this.hurtResistantTime > 0) this.hurtResistantTime--;
            else this.lastDamage = 0;
        }

        public boolean canRemove() {
            return this.hurtResistantTime == 0 && this.lastDamage == 0;
        }
    }

    /** Idle reset, higher phases harder to re-enter, no behavior after max health recovery **/
    @SubscribeEvent(priority = EventPriority.LOWEST)
    public static void onLivingHeal(LivingHealEvent event) {
        if(event.isCanceled()) return;
        EntityLivingBase recovering = event.getEntityLiving();
        if(recovering.getEntityWorld().isRemote) return;
        if(!ForgeConfigHandler.majorFeaturesConfig.bossConfig.bossIdleReset) return;

        if(recovering instanceof BaseCreatureEntity) {
            BaseCreatureEntity recoveringCreature = (BaseCreatureEntity) recovering;
            if(recoveringCreature.updateTick % 20 != 0) return;

            if(recoveringCreature.isBossAlways() && recovering.getHealth() < recovering.getMaxHealth() && recoveringCreature.playerTargets.isEmpty()) {
                if(recoveringCreature instanceof EntityRahovart) {
                    EntityRahovart rahovart = (EntityRahovart) recoveringCreature;
                    // Make higher phase mechanics active
                    if(rahovart.getBattlePhase() >= 2) {
                        rahovart.hellfireEnergy = 100;
                    }
                    else if(rahovart.getBattlePhase() == 1) {
                        rahovart.hellfireEnergy = 99;
                    }
                    // No penalty for starting phase
                }
                if(recoveringCreature instanceof EntityAsmodeus) {
                    EntityAsmodeus asmodeus = (EntityAsmodeus) recoveringCreature;
                    // Make higher phase mechanics active
                    if(asmodeus.getBattlePhase() > 0) {
                        asmodeus.hellshieldAstarothRespawnTime = 0;
                        asmodeus.rebuildAstarothRespawnTime = 0;
                    }
                    // No penalty for starting phase
                    else if(!asmodeus.astarothMinions.isEmpty()) {
                        for(EntityAstaroth astaroth : new ArrayList<>(asmodeus.astarothMinions)) {
                            astaroth.setDead();
                        }
                    }
                }
                if(recoveringCreature instanceof EntityAmalgalich && recoveringCreature instanceof IBaseCreatureEntity_AnimatedGoalMixin) {
                    // Keep consumption ready in 2 seconds
                    EntityAmalgalich amalgalich = (EntityAmalgalich) recoveringCreature;
                    IBaseCreatureEntity_AnimatedGoalMixin consumption = (IBaseCreatureEntity_AnimatedGoalMixin) recoveringCreature;
                    if(!amalgalich.extraAnimation01()) {
                        consumption.lycanitesTweaks$setForceGoalCooldown(40);
                    }
                }
            }
        }
    }

    @SubscribeEvent(priority = EventPriority.LOWEST)
    public static void onLivingDamage(LivingDamageEvent event) {
        if(event.isCanceled()) return;
        EntityLivingBase victim = event.getEntityLiving();
        if(victim.getEntityWorld().isRemote) return;

        if(victim instanceof BaseCreatureEntity) {
            BaseCreatureEntity victimCreature = (BaseCreatureEntity) victim;
            Entity attacker = event.getSource().getTrueSource();
            if(victimCreature.isBossAlways() && attacker instanceof EntityPlayer && victimCreature.playerTargets.contains(attacker)) {
                if (!shouldPerformRetaliation(victimCreature, attacker)) return;
                if (victim.getRNG().nextFloat() >= ForgeConfigHandler.majorFeaturesConfig.bossConfig.bossAntiAirChance) return;

                if(victimCreature instanceof EntityRahovart) {
                    handleRahovartRetaliation((EntityRahovart) victimCreature, (EntityLivingBase) attacker);
                }
                if(victimCreature instanceof EntityAsmodeus) {
                    handleAsmodeusRetaliation((EntityAsmodeus) victimCreature, (EntityLivingBase) attacker);
                }
                if(victimCreature instanceof EntityAmalgalich) {
                    handleAmalgalichRetaliation((EntityAmalgalich) victimCreature, (EntityLivingBase) attacker);
                }
            }
        }
    }

    /** Anti-air and anti-wall **/
    private static boolean shouldPerformRetaliation(Entity boss, Entity attacker) {
        if(attacker instanceof EntityPlayer) {
            EntityPlayer player = (EntityPlayer) attacker;
            if(!player.canEntityBeSeen(boss) && !(boss instanceof EntityAsmodeus))
                return ForgeConfigHandler.majorFeaturesConfig.bossConfig.bossAttackWall;

            if (ForgeConfigHandler.majorFeaturesConfig.bossConfig.bossAntiFlightPosY > 0
                    && attacker.posY > boss.posY + ForgeConfigHandler.majorFeaturesConfig.bossConfig.bossAntiFlightPosY) {
                return !player.onGround;
            }
        }
        return false;
    }

    /** Shoots hard to dodge **/
    private static void handleAmalgalichRetaliation(EntityAmalgalich amalgalich, EntityLivingBase target) {
        if(ForgeConfigHandler.majorFeaturesConfig.amalgalichConfig.bossTweaksAmalgalich) {
            if(target != null) {
                // Soft guaranteed damage, hard to doge
                BaseProjectileEntity chaseProjectile = performProjectileAttack(ForgeConfigHandler.majorFeaturesConfig.amalgalichConfig.targetedProjectile, amalgalich, target, 0, LICHFIRE_SPEED * 3F, 4.0F, 24, 0);
                if(chaseProjectile != null) {
                    applyHomingBehaviour(chaseProjectile, target, HEAVY_PROJECTILE_SPEED * 3F, 10, 0,0, 180, false, false);
                }

                // Dodge able, requires speed
                List<BaseProjectileEntity> spreadProjectiles = performSpreadAttack(ForgeConfigHandler.majorFeaturesConfig.amalgalichConfig.mainProjectileAll, amalgalich, target, HEAVY_PROJECTILE_SPEED * 3F, 8.0F, true);
                spreadProjectiles.forEach(projectile -> applyHomingBehaviour(projectile, target, 0F, 1, 0, 5, 30, true, true));
            }
        }
    }

    /** Respawn Astaroths, shoot hard to dodge if can't **/
    private static void handleAsmodeusRetaliation(EntityAsmodeus asmodeus, EntityLivingBase target) {
        if(ForgeConfigHandler.majorFeaturesConfig.asmodeusConfig.bossTweaksAsmodeus) {
            if(target != null) {
                // Soft guaranteed damage, hard to doge
                if(!asmodeus.astarothMinions.isEmpty()) {
                    boolean spawnHoming;
                    if(asmodeus.getBattlePhase() >= 2) {
                        spawnHoming = asmodeus.astarothMinions.size() >= ForgeConfigHandler.majorFeaturesConfig.asmodeusConfig.astarothsSummonCountP3;
                    }
                    else {
                        spawnHoming = asmodeus.astarothMinions.size() >= ForgeConfigHandler.majorFeaturesConfig.asmodeusConfig.astarothsSummonCountP2;
                    }

                    if(spawnHoming) {
                        List<BaseProjectileEntity> spreadProjectiles = performSpreadAttack(ForgeConfigHandler.majorFeaturesConfig.asmodeusConfig.devilstarProjectile, asmodeus, target, DEVILSTAR_SPEED * 3F, 4.0F, false);
                        spreadProjectiles.forEach(projectile -> applyHomingBehaviour(projectile, target, 0F, 5, 10, 0, 180, false, true));
                    }
                }

                // Dodge able, stop chasing if hit pillar
                BaseProjectileEntity chaseProjectile = performProjectileAttack(ForgeConfigHandler.majorFeaturesConfig.asmodeusConfig.additionalProjectileAll, asmodeus, target, 0, CHAOSORB_SPEED * 3F, 8.0F, 24, 0);
                if(chaseProjectile != null) {
                    applyHomingBehaviour(chaseProjectile, target, CHAOSORB_SPEED * 3F, 1, 20, 100, 180, true, true);
                }
            }
        }

        // Burst with current stamina
        asmodeus.aiRangedAttack.attackOnCooldown = false;
        asmodeus.attackHitscan(asmodeus.getAttackTarget(), asmodeus.getAttackTarget() instanceof EntityPlayer ? 1 : 10);
        // Respawn Faster
        asmodeus.hellshieldAstarothRespawnTime--;
        asmodeus.rebuildAstarothRespawnTime--;
    }

    /** Prioritizes sacrificing minions, if can't, shoot target **/
    private static void handleRahovartRetaliation(EntityRahovart rahovart, EntityLivingBase target) {
        EntityLivingBase sacrifice = null;
        List<EntityLivingBase> sacrificePool = new ArrayList<>();
        if(!rahovart.hellfireBehemothMinions.isEmpty()) {
            sacrificePool.addAll(rahovart.hellfireBehemothMinions);
        }
        else if(!rahovart.hellfireBelphMinions.isEmpty()) {
            sacrificePool.addAll(rahovart.hellfireBelphMinions);
        }
        else {
            sacrificePool.addAll(rahovart.minions);
        }
        if(!sacrificePool.isEmpty()) {
            sacrifice = sacrificePool.get(rahovart.getRNG().nextInt(sacrificePool.size()));
        }

        if(rahovart.hellfireBarriers.size() >= 10 || rahovart.hellfireWallTime != 0)
            sacrifice = null;

        // Shoot and sacrifice
        if(ForgeConfigHandler.majorFeaturesConfig.rahovartConfig.bossTweaksRahovart) {
            // Shoot a Wraith Skull
            if(sacrifice != null && sacrifice.isEntityAlive()) {
                BaseProjectileEntity sacrificeProjectile = performProjectileAttack(ForgeConfigHandler.majorFeaturesConfig.rahovartConfig.mainProjectileTarget, rahovart, sacrifice, 0.0F, HEAVY_PROJECTILE_SPEED * 3F, 8.0F, 0.0F, 0);
                if(sacrificeProjectile != null) {
                    applyHomingBehaviour(sacrificeProjectile, sacrifice, HEAVY_PROJECTILE_SPEED * 3F, 1, 0, 0, 180, true, true);
                }
            }

            if(target != null) {
                // Soft guaranteed damage, hard to doge, only if no minions to sacrifice
                if(sacrifice == null) {
                    BaseProjectileEntity chaseProjectile = performProjectileAttack(ForgeConfigHandler.majorFeaturesConfig.rahovartConfig.mainProjectileTarget,
                            rahovart, target,
                            0.0F, HEAVY_PROJECTILE_SPEED * 3F, 8.0F, 0.0F, 0);
                    if(chaseProjectile != null) {
                        applyHomingBehaviour(chaseProjectile, target, HEAVY_PROJECTILE_SPEED * 3F, 1, 0, 0, 180, true, true );
                    }
                }
                // Dodge able, requires speed
                List<BaseProjectileEntity> spreadProjectile = performSpreadAttack(ForgeConfigHandler.majorFeaturesConfig.rahovartConfig.mainProjectileAll, rahovart, target, HEAVY_PROJECTILE_SPEED * 3F, 8.0F, true);
                spreadProjectile.forEach(projectile -> applyHomingBehaviour(projectile, target, 0F, 1, 0, 5, 15, true, true ));
            }
        }
        // Explode and sacrifice
        else {
            if(rahovart.getBattlePhase() < 2) {
                // Explodes on 1s cycles
                if(sacrifice instanceof EntityBelph) {
                    ((EntityBelph) sacrifice).hellfireEnergy = 100;
                }
                else if(sacrifice instanceof EntityBehemoth) {
                    ((EntityBehemoth) sacrifice).hellfireEnergy = 100;
                }
            }
            else if(sacrifice != null) {
                rahovart.hellfireEnergy += 20;
                rahovart.getEntityWorld().createExplosion(sacrifice, sacrifice.posX, sacrifice.posY, sacrifice.posZ, 1, false);
                sacrifice.setDead();
            }
        }
    }

    private static void applyHomingBehaviour(BaseProjectileEntity projectile, Entity target, float speed, int tickRate, int startupTick, int duration, double degreesPerTick, boolean stopOnContact, boolean stopOnDamage) {
        if(target != null && projectile instanceof ICustomProjectileEntity_InstanceModificationMixin) {
            ICustomProjectileEntity_InstanceModificationMixin bonusEffect = (ICustomProjectileEntity_InstanceModificationMixin) projectile;
            bonusEffect.lycanitesTweaks$addBehavior(
                    new InstanceBehaviourHomeOnEntity()
                            .setTarget(target, speed == 0F ? 1F : speed)
                            .setTickRate(tickRate)
                            .setWindUp(startupTick)
                            .setDuration(duration)
                            .setTurnRate(degreesPerTick)
                            .setMaintainSpeed(speed != 0F)
                            .setStopAfterContact(stopOnContact)
                            .setStopAfterDamage(stopOnDamage)
            );
        }
    }

    // Archvile overhead is 0.5 Velocity 4.0 Inaccuracy, meant to be similar to the Wraith Sigil
    private static List<BaseProjectileEntity> performSpreadAttack(String projectileName, @Nonnull BaseCreatureEntity creature, @Nonnull EntityLivingBase target, float velocity, float scale, boolean overheadFlying) {
        List<BaseProjectileEntity> projectiles = new ArrayList<>();

        if(overheadFlying) {
            if (target.getRidingEntity() != null) overheadFlying = !target.getRidingEntity().onGround;
            else if (target instanceof EntityPlayer) {
                EntityPlayer player = (EntityPlayer) target;
                if (player.capabilities.allowFlying) overheadFlying = player.capabilities.isFlying;
            }
            else overheadFlying = target.isElytraFlying();
        }

        double overheadHeight = overheadFlying ? 6 + creature.getRNG().nextDouble() * 9 : 0;
        for(int i = -2; i <= 2; i++) {
            projectiles.add(performProjectileAttack(projectileName, creature, target, (float) Math.toRadians(5 * i), velocity, scale, 24, overheadHeight));
        }
        return projectiles;
    }

    /** Shot from entity or spawned overhead **/
    private static BaseProjectileEntity performProjectileAttack(String projectileName, @Nonnull BaseCreatureEntity creature, @Nonnull EntityLivingBase target, float angle, float velocity, float scale, float inaccuracy, double overheadHeight) {
        ProjectileInfo projectileInfo = ProjectileManager.getInstance().getProjectile(projectileName);
        BaseProjectileEntity projectile = projectileInfo.createProjectile(creature.getEntityWorld(), creature);
        if(projectile == null) return null;

        if(overheadHeight != 0) {
            projectile.setProjectileScale(scale);
            projectile.shoot(0, -1, 0, velocity, inaccuracy);
            projectile.setPosition(target.getPosition().getX() + 0.5D, target.getPosition().getY() + target.height + overheadHeight, target.getPosition().getZ() + 0.5D);
            creature.getEntityWorld().spawnEntity(projectile);
            if(projectile.getLaunchSound() != null) {
                projectile.playSound(projectile.getLaunchSound(), 1.0F, 1.0F / (creature.getRNG().nextFloat() * 0.4F + 0.8F));
            }
        }
        else {
            creature.fireProjectile(projectile, target,
                    creature.getDistance(target), angle, Vec3d.ZERO,
                    velocity, scale, inaccuracy);
        }
        return projectile;
    }
}

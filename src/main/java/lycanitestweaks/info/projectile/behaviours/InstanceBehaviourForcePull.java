package lycanitestweaks.info.projectile.behaviours;

import com.google.gson.JsonObject;
import com.lycanitesmobs.core.entity.BaseProjectileEntity;
import com.lycanitesmobs.core.entity.CustomProjectileEntity;
import lycanitestweaks.info.projectile.behaviours.base.AdditionalProjectileBehaviour;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.network.play.server.SPacketEntityVelocity;
import net.minecraft.util.math.MathHelper;
import net.minecraft.world.World;

/** {@link com.lycanitesmobs.core.entity.goals.actions.abilities.ForceGoal#updateTask()} **/
public class InstanceBehaviourForcePull extends AdditionalProjectileBehaviour {

    // Properties:
    protected int duration = 10 * 20;
    protected int windUp = 3 * 20;
    protected float range = 15 * 20;
    protected float force = 1F;

    protected String trigger = "onUpdate";

    protected boolean windUpForce = false;
    protected boolean dismountTargets = false;

    protected String entityToFollow = "self";

    public InstanceBehaviourForcePull setDuration(int duration) {
        this.duration = duration;
        return this;
    }

    public InstanceBehaviourForcePull setWindUp(int windUp) {
        this.windUp = windUp;
        return this;
    }

    public InstanceBehaviourForcePull setRange(float range) {
        this.range = range;
        return this;
    }

    public InstanceBehaviourForcePull setForce(float force) {
        this.force = force;
        return this;
    }

    public InstanceBehaviourForcePull setOnTrigger(String trigger) {
        this.trigger = trigger;
        return this;
    }

    public InstanceBehaviourForcePull setWindUpForce(boolean windUpForce) {
        this.windUpForce = windUpForce;
        return this;
    }

    public InstanceBehaviourForcePull setDismountTargets(boolean dismountTargets) {
        this.dismountTargets = dismountTargets;
        return this;
    }

    public InstanceBehaviourForcePull setEntityToFollow(String entityToFollow) {
        this.entityToFollow = entityToFollow;
        return this;
    }

    @Override
    public void loadFromJSON(JsonObject json) {
        if(json.has("duration"))
            this.duration = json.get("duration").getAsInt();
        if(json.has("windUp"))
            this.windUp = json.get("windUp").getAsInt();

        if(json.has("range"))
            this.range = json.get("range").getAsFloat();
        if(json.has("force"))
            this.force = json.get("force").getAsFloat();

        if(json.has("onTrigger"))
            this.trigger = json.get("onTrigger").getAsString();

        if(json.has("windUpForce"))
            this.windUpForce = json.get("windUpForce").getAsBoolean();
        if(json.has("dismountTargets"))
            this.dismountTargets = json.get("dismountTargets").getAsBoolean();

        if(json.has("entityToFollow"))
            this.entityToFollow = json.get("entityToFollow").toString();
    }

    @Override
    public void onProjectileUpdate(BaseProjectileEntity projectile) {
        if(this.trigger.equals("onUpdate"))
            applyPassiveForce(projectile);
    }

    @Override
    public boolean canDamage(BaseProjectileEntity projectile, World world, EntityLivingBase target, boolean canDamage) {
        if(this.trigger.equals("onContact"))
            applyTargetedForce(projectile, target);

        return super.canDamage(projectile, world, target, canDamage);
    }

    @Override
    public void onProjectileDamage(BaseProjectileEntity projectile, World world, EntityLivingBase target, float damage) {
        if(this.trigger.equals("onDamage"))
            applyTargetedForce(projectile, target);
    }

    protected Entity getEntityToFollow(BaseProjectileEntity projectile) {
        Entity entityToFollow = null;
        if(projectile instanceof CustomProjectileEntity && this.entityToFollow.equals("parent")) {
            CustomProjectileEntity customProjectile = (CustomProjectileEntity) projectile;
            if(customProjectile.getParent() != null) {
                entityToFollow = customProjectile.getParent();
            }

        }
        else if(this.entityToFollow.equals("attacker")) {
            if(projectile.getThrower() != null) {
                entityToFollow = projectile.getThrower();
            }
        }
        else if(this.entityToFollow.equals("self")) {
            entityToFollow = projectile;
        }

        return entityToFollow;
    }

    protected void applyTargetedForce(BaseProjectileEntity projectile, Entity entity) {
        if(this.duration != 0 && projectile.ticksExisted > this.duration) return;

        Entity centerTarget = getEntityToFollow(projectile);
        if(centerTarget == null) return;

        double motionCap = -this.force;
        double factor = -this.force * 0.1D;
        if(projectile.ticksExisted < this.windUp) {
            if(!this.windUpForce) {
                return;
            }
            factor *= (double) projectile.ticksExisted / this.windUp;
        }

        applyForce(centerTarget, entity, motionCap, factor);
    }

    protected void applyPassiveForce(BaseProjectileEntity projectile) {
        if(this.duration != 0 && projectile.ticksExisted > this.duration) return;

        Entity centerTarget = getEntityToFollow(projectile);
        if(centerTarget == null) return;

        double motionCap = -this.force;
        double factor = -this.force * 0.1D;
        if(projectile.ticksExisted < this.windUp) {
            if(!this.windUpForce) {
                return;
            }
            factor *= (double) projectile.ticksExisted / this.windUp;
        }

        for(Entity entity : projectile.world.getEntitiesWithinAABB(EntityLivingBase.class, projectile.getEntityBoundingBox().grow(this.range), entity -> this.isValidTarget(projectile, entity))) {
            applyForce(centerTarget, entity, motionCap, factor);
        }
    }

    protected void applyForce(Entity centerTarget, Entity forceTarget, double motionCap, double factor) {
        double xDist = centerTarget.posX - forceTarget.posX;
        double yDist = centerTarget.posY - forceTarget.posY;
        double zDist = centerTarget.posZ - forceTarget.posZ;
        double xzDist = Math.max(MathHelper.sqrt(xDist * xDist + zDist * zDist), 0.01D);

        if (forceTarget.motionX < motionCap && forceTarget.motionX > -motionCap && forceTarget.motionZ < motionCap && forceTarget.motionZ > -motionCap) {
            forceTarget.addVelocity(
                    ((xDist / xzDist) * factor) + (forceTarget.motionX * factor),
                    (yDist * factor * 0.25D) + (forceTarget.motionY * factor * 0.25D),
                    ((zDist / xzDist) * factor) + (forceTarget.motionZ * factor)
            );
        }
        if(this.dismountTargets && forceTarget.getRidingEntity() != null) {
            forceTarget.dismountRidingEntity();
        }

        if(forceTarget instanceof EntityPlayerMP) {
            ((EntityPlayerMP) forceTarget).connection.sendPacket(new SPacketEntityVelocity(forceTarget));
        }
    }

    public boolean isValidTarget(BaseProjectileEntity projectile, EntityLivingBase target) {
        if(target == projectile.getThrower()) {
            return false;
        }
        if (target instanceof EntityPlayer) {
            EntityPlayer player = (EntityPlayer) target;
            if (player.capabilities.isCreativeMode || player.isSpectator()) {
                return false;
            }
        }
        return true;
    }
}

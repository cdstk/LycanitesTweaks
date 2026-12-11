package lycanitestweaks.info.projectile.behaviours;

import com.google.gson.JsonObject;
import com.lycanitesmobs.core.entity.BaseProjectileEntity;
import com.lycanitesmobs.core.info.projectile.behaviours.ProjectileBehaviour;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.World;

import java.util.List;

/** Homing projectile behavior that either maintains an expected speed or uses current **/
public class ProjectileBehaviourHomeOnEntity extends ProjectileBehaviour {

    protected Entity target = null;
    protected Double maintainedSpeed = null;

    protected int tickRate = 1;
    protected int windUp = 0;
    protected int duration = 0;
    protected double degreesPerTick = 180;

    protected boolean maintainSpeed = false; // Maintains a speed sampled when finding Target
    protected boolean stopAfterDamage = true; // Damage entity
    protected boolean stopAfterContact = true; // Contact with entity or block

    public ProjectileBehaviourHomeOnEntity setTarget(Entity target) {
        this.target = target;
        return this;
    }

    public ProjectileBehaviourHomeOnEntity setTarget(Entity target, float speed) {
        if(target != null) {
            this.setTarget(target);
            this.setMaintainedSpeed((double) speed);
        }
        return this;
    }

    public ProjectileBehaviourHomeOnEntity setMaintainedSpeed(Double speed) {
        this.maintainedSpeed = speed;
        return this;
    }

    public ProjectileBehaviourHomeOnEntity setTickRate(int tickRate) {
        this.tickRate = tickRate;
        return this;
    }

    public ProjectileBehaviourHomeOnEntity setWindUp(int windUp) {
        this.windUp = windUp;
        return this;
    }

    public ProjectileBehaviourHomeOnEntity setDuration(int duration) {
        this.duration = duration;
        return this;
    }

    public ProjectileBehaviourHomeOnEntity setTurnRate(double degreesPerTick) {
        this.degreesPerTick = degreesPerTick;
        return this;
    }

    public ProjectileBehaviourHomeOnEntity setMaintainSpeed(boolean maintainSpeed) {
        this.maintainSpeed = maintainSpeed;
        return this;
    }

    public ProjectileBehaviourHomeOnEntity setStopAfterDamage(boolean stop) {
        this.stopAfterDamage = stop;
        return this;
    }

    public ProjectileBehaviourHomeOnEntity setStopAfterContact(boolean stop) {
        this.stopAfterContact = stop;
        return this;
    }

    @Override
    public void loadFromJSON(JsonObject json) {

    }

    @Override
    public void onProjectileUpdate(BaseProjectileEntity projectile) {
        if(this.maintainedSpeed == null) {
            if(this.target == null) {
                // Do not set on spawn tick, not added to world
                if(projectile.ticksExisted > 0) {
                    trySelectTarget(projectile);
                }
            }
        }
        else {
            if(projectile.updateTick % this.tickRate != 0) return;
            if(this.windUp != 0 && projectile.ticksExisted < this.windUp) return;
            if(this.duration != 0 && projectile.ticksExisted > this.duration) return;
            if(this.maintainedSpeed == 0.0D) return;

            headTowardsTarget(projectile);
        }
    }

    @Override
    public boolean canDamage(BaseProjectileEntity projectile, World world, EntityLivingBase target, boolean canDamage) {
        if(this.stopAfterContact) {
            this.target = null;
            this.maintainedSpeed = 0.0D;
        }
        return super.canDamage(projectile, world, target, canDamage);
    }

    @Override
    public void onProjectileImpact(BaseProjectileEntity projectile, World world, BlockPos pos) {
        super.onProjectileImpact(projectile, world, pos);
        if(this.stopAfterContact) {
            this.target = null;
            this.maintainedSpeed = 0.0D;
        }
    }

    @Override
    public void onProjectileDamage(BaseProjectileEntity projectile, World world, EntityLivingBase target, float damage) {
        super.onProjectileDamage(projectile, world, target, damage);
        if(this.stopAfterDamage) {
            this.target = null;
            this.maintainedSpeed = 0.0D;
        }
    }

    protected void trySelectTarget(BaseProjectileEntity projectile) {
        EntityLivingBase entityLivingBase = projectile.getThrower();
        if(entityLivingBase != null) {
            this.target = entityLivingBase.getAttackingEntity();
            if(this.maintainSpeed) {
                Vec3d currentVel = new Vec3d(projectile.motionX, projectile.motionY, projectile.motionZ);
                this.maintainedSpeed = currentVel.length();
            }
            else {
                this.maintainedSpeed = 0.0D;
            }
        }
    }

    protected void headTowardsTarget(BaseProjectileEntity projectile) {
        if(this.target != null && this.target.isEntityAlive()) {
            // Use vector to scale velocity, delta pos
            Vec3d toTarget = new Vec3d(
                    this.target.posX - projectile.posX,
                    this.target.posY + (this.target.height * 0.5D) - projectile.posY,
                    this.target.posZ - projectile.posZ
            );

            if (toTarget.lengthSquared() < 0.0001D) {
                return;
            }

            // Current speed vec
            Vec3d currentVel = new Vec3d(projectile.motionX, projectile.motionY, projectile.motionZ);
            double currentSpeed = currentVel.length(); // Use .lengthVector() on older 1.12 MCP mappings

            // Current direction vec
            Vec3d desiredDir = toTarget.normalize();
            Vec3d currentDir = currentSpeed > 0.001D ? currentVel.normalize() : desiredDir;
            Vec3d newDir = rotateTowards(currentDir, desiredDir, Math.toRadians(this.degreesPerTick));

            double speed = this.maintainSpeed ? this.maintainedSpeed : currentSpeed;
            projectile.motionX = newDir.x * speed;
            projectile.motionY = newDir.y * speed;
            projectile.motionZ = newDir.z * speed;

            collideWithNearbySiblings(projectile);

            projectile.velocityChanged = true;
        }
    }

    protected Vec3d rotateTowards(Vec3d currentDir, Vec3d targetDir, double maxRadians) {
        // Angle between, check for NaN
        double dot = MathHelper.clamp(currentDir.dotProduct(targetDir), -1.0D, 1.0D);
        double angle = Math.acos(dot);

        // Already within
        if (angle < 0.0001D || angle <= maxRadians) {
            return targetDir;
        }

        // 1 to 2 vectors to calc axis
        Vec3d axis = currentDir.crossProduct(targetDir);
        if (axis.lengthSquared() < 0.0001D) {
            axis = Math.abs(currentDir.y) < 0.99D
                    ? currentDir.crossProduct(new Vec3d(0, 1, 0))
                    : currentDir.crossProduct(new Vec3d(1, 0, 0));
        }
        axis = axis.normalize();

        double cos = Math.cos(maxRadians);
        double sin = Math.sin(maxRadians);

        return currentDir.scale(cos)
                .add(axis.crossProduct(currentDir).scale(sin))
                .add(axis.scale(axis.dotProduct(currentDir) * (1.0D - cos)))
                .normalize();
    }

    /** Filtered {@link net.minecraft.entity.EntityLivingBase#collideWithNearbyEntities()} **/
    protected void collideWithNearbySiblings(BaseProjectileEntity projectile) {
        // Look for siblings, has to be more exact than just class
        List<? extends BaseProjectileEntity> siblings = projectile.world.getEntitiesWithinAABB(
                projectile.getClass(),
                projectile.getEntityBoundingBox(),
                other -> other != null && other != projectile && other.isEntityAlive() && projectile.entityName.equals(other.entityName)
        );

        if (siblings.isEmpty()) {
            return;
        }

        // Unlike vanilla, apply vertical collision motion
        for (BaseProjectileEntity other : siblings) {
            double dx = projectile.posX - other.posX;
            double dy = projectile.posY - other.posY;
            double dz = projectile.posZ - other.posZ;

            double deltaMax = MathHelper.absMax(dx, dz);
            deltaMax = MathHelper.absMax(deltaMax, dy);

            if (deltaMax >= 1 / 100D) {
                deltaMax = MathHelper.sqrt(deltaMax);
                dx /= deltaMax;
                dy /= deltaMax;
                dz /= deltaMax;
                double fallOff = 1.0D / deltaMax;

                if (fallOff > 1.0D) {
                    fallOff = 1.0D;
                }

                dx *= fallOff;
                dy *= fallOff;
                dz *= fallOff;
                dx /= 20;
                dy /= 20;
                dz /= 20;
                dx *= 1.0F - projectile.entityCollisionReduction;
                dy *= 1.0F - projectile.entityCollisionReduction;
                dz *= 1.0F - projectile.entityCollisionReduction;


                projectile.addVelocity(-dx, -dy, -dz);
                other.addVelocity(dx, dy, dz);
            }
        }
    }
}

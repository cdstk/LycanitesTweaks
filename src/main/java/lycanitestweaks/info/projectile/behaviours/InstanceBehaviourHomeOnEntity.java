package lycanitestweaks.info.projectile.behaviours;

import com.google.gson.JsonObject;
import com.lycanitesmobs.core.entity.BaseProjectileEntity;
import lycanitestweaks.info.projectile.behaviours.base.AdditionalProjectileBehaviour;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.World;

import javax.annotation.Nullable;
import java.util.List;

/** Homing projectile behavior that either maintains an expected speed or uses current **/
public class InstanceBehaviourHomeOnEntity extends AdditionalProjectileBehaviour {

    protected Entity target = null;
    private Double followSpeed = null;

    protected int tickRate = 1;
    protected int windUp = 0;
    protected int duration = 0;
    protected double degreesPerTick = 180;

    protected boolean maintainSpeed = true; // Maintains a speed sampled when finding Target
    protected boolean stopAfterDamage = true; // Damage entity
    protected boolean stopAfterContact = true; // Contact with entity or block

    public InstanceBehaviourHomeOnEntity setTarget(Entity target) {
        this.target = target;
        return this;
    }

    public InstanceBehaviourHomeOnEntity setTarget(Entity target, float speed) {
        if(target != null) {
            this.setTarget(target);
            this.setFollowSpeed((double) speed);
        }
        return this;
    }

    public InstanceBehaviourHomeOnEntity setFollowSpeed(Double speed) {
        this.followSpeed = speed;
        return this;
    }

    public InstanceBehaviourHomeOnEntity setTickRate(int tickRate) {
        this.tickRate = tickRate;
        return this;
    }

    public InstanceBehaviourHomeOnEntity setWindUp(int windUp) {
        this.windUp = windUp;
        return this;
    }

    public InstanceBehaviourHomeOnEntity setDuration(int duration) {
        this.duration = duration;
        return this;
    }

    public InstanceBehaviourHomeOnEntity setTurnRate(double degreesPerTick) {
        this.degreesPerTick = degreesPerTick;
        return this;
    }

    public InstanceBehaviourHomeOnEntity setMaintainSpeed(boolean maintainSpeed) {
        this.maintainSpeed = maintainSpeed;
        return this;
    }

    public InstanceBehaviourHomeOnEntity setStopAfterDamage(boolean stop) {
        this.stopAfterDamage = stop;
        return this;
    }

    public InstanceBehaviourHomeOnEntity setStopAfterContact(boolean stop) {
        this.stopAfterContact = stop;
        return this;
    }

    @Override
    public void loadFromJSON(JsonObject json) {
        if(json.has("tickRate"))
            this.tickRate = json.get("tickRate").getAsInt();
        if(json.has("windUp"))
            this.windUp = json.get("windUp").getAsInt();
        if(json.has("duration"))
            this.duration = json.get("duration").getAsInt();
        if(json.has("degreesPerTick"))
            this.degreesPerTick = json.get("degreesPerTick").getAsDouble();

        if(json.has("stopAfterDamage"))
            this.stopAfterDamage = json.get("stopAfterDamage").getAsBoolean();
        if(json.has("stopAfterContact"))
            this.stopAfterContact = json.get("stopAfterContact").getAsBoolean();

        if(json.has("followSpeed")) {
            this.maintainSpeed = false;
            this.followSpeed = json.get("followSpeed").getAsDouble();
        }
        else {
            this.maintainSpeed = true;
            this.followSpeed = null;
        }
    }

    @Override
    public void onInitialShoot(BaseProjectileEntity projectile, World world, @Nullable EntityLivingBase target) {
        if(world.isRemote) return;
        this.target = target;
    }

    @Override
    public void onProjectileUpdate(BaseProjectileEntity projectile) {
        if(projectile.world.isRemote) return;
        if(this.target == null) return;

        if(this.followSpeed == null) {
            // Do not set on spawn tick, not added to world
            if(projectile.ticksExisted > 0) {
                if(this.maintainSpeed) {
                    Vec3d currentVel = new Vec3d(projectile.motionX, projectile.motionY, projectile.motionZ);
                    this.followSpeed = currentVel.length();
                }
                else {
                    this.followSpeed = 0.0D;
                }
            }
        }
        else {
            if(projectile.updateTick % this.tickRate != 0) return;
            if(this.windUp != 0 && projectile.ticksExisted < this.windUp) return;
            if(this.duration != 0 && projectile.ticksExisted > this.duration) return;
            if(this.followSpeed == 0.0D) return;

            headTowardsTarget(projectile);
        }
    }

    @Override
    public boolean canDamage(BaseProjectileEntity projectile, World world, EntityLivingBase target, boolean canDamage) {
        if(this.stopAfterContact) {
            this.target = null;
        }
        return super.canDamage(projectile, world, target, canDamage);
    }

    @Override
    public void onProjectileImpact(BaseProjectileEntity projectile, World world, BlockPos pos) {
        super.onProjectileImpact(projectile, world, pos);
        if(this.stopAfterContact) {
            this.target = null;
        }
    }

    @Override
    public void onProjectileDamage(BaseProjectileEntity projectile, World world, EntityLivingBase target, float damage) {
        super.onProjectileDamage(projectile, world, target, damage);
        if(this.stopAfterDamage) {
            this.target = null;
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

            double speed = this.maintainSpeed ? this.followSpeed : currentSpeed;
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

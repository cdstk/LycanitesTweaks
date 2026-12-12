package lycanitestweaks.info.projectile.behaviours;

import com.google.gson.JsonObject;
import com.lycanitesmobs.core.entity.BaseCreatureEntity;
import com.lycanitesmobs.core.entity.BaseProjectileEntity;
import com.lycanitesmobs.core.entity.CustomProjectileEntity;
import com.lycanitesmobs.core.info.projectile.ProjectileInfo;
import com.lycanitesmobs.core.info.projectile.behaviours.ProjectileBehaviour;
import lycanitestweaks.info.projectile.behaviours.base.AdditionalProjectileBehaviour;
import lycanitestweaks.util.ICustomProjectileEntity_InstanceModificationMixin;
import lycanitestweaks.util.LycanitesEntityUtil;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.World;

import javax.annotation.Nullable;
import java.util.ArrayList;
import java.util.List;
import java.util.Random;
import java.util.stream.Collectors;

//  TODO Finalize this, currently not publicly documented, angle and Vec3d offset not used as mob usage is dynamic
public class InstanceBehaviourInitialShot extends AdditionalProjectileBehaviour {

    // General Properties
    /** The pattern to fire projectiles in. Can be 'overhead, 'simple', 'spread', 'rapidfire', or 'ring'. **/
    protected String projectilePattern = "simple";

    /** How many projectiles to fire per round. **/
    protected int count = 1;

    /** The x spread for the spread projectile pattern. **/
    protected double spreadX = 45.0D;

    /** The y spread for the spread projectile pattern. **/
    protected double spreadY = 10.0D;

    /** The range in degrees for the ring pattern. **/
    protected double ringRange = 0;

    protected float velocity = 1F;
    protected float scale = 1F;
    protected float inaccuracy = 0F;

    public InstanceBehaviourInitialShot setProjectilePattern(String pattern) {
        this.projectilePattern = pattern;
        return this;
    }

    public InstanceBehaviourInitialShot setProjectileCount(int count) {
        this.count = count;
        return this;
    }

    public InstanceBehaviourInitialShot setSpreadX(double spread) {
        this.spreadX = spread;
        return this;
    }

    public InstanceBehaviourInitialShot setSpreadY(double spread) {
        this.spreadY = spread;
        return this;
    }

    public InstanceBehaviourInitialShot setRingRange(double range) {
        this.ringRange = range;
        return this;
    }

    public InstanceBehaviourInitialShot setVelocity(float velocity) {
        this.velocity = velocity;
        return this;
    }

    public InstanceBehaviourInitialShot setScale(float scale) {
        this.scale = scale;
        return this;
    }

    public InstanceBehaviourInitialShot setInaccuracy(float inaccuracy) {
        this.inaccuracy = inaccuracy;
        return this;
    }

    @Override
    public void loadFromJSON(JsonObject json) {
        if(json.has("projectilePattern"))
            this.projectilePattern = json.get("projectilePattern").getAsString();
        if(json.has("count"))
            this.count = json.get("count").getAsInt();
        if(json.has("spreadX"))
            this.spreadX = json.get("spreadX").getAsDouble();
        if(json.has("spreadY"))
            this.spreadY = json.get("spreadY").getAsDouble();
        if(json.has("ringRange"))
            this.ringRange = json.get("ringRange").getAsDouble();

        if(json.has("velocity"))
            this.velocity = json.get("velocity").getAsFloat();
        if(json.has("scale"))
            this.scale = json.get("scale").getAsFloat();
        if(json.has("inaccuracy"))
            this.inaccuracy = json.get("inaccuracy").getAsFloat();
    }

    @Override
    public void onInitialShoot(BaseProjectileEntity projectile, World world, @Nullable EntityLivingBase target) {
        if(world.isRemote) return;

        EntityLivingBase shooter = projectile.getThrower();
        Entity shotReference = shooter != null
                ? shooter
                : projectile;
        Random random = shooter != null
                ? shooter.getRNG()
                : world.rand;
        Vec3d firePos = new Vec3d(shotReference.posX, shotReference.posY + (shotReference.getEyeHeight()), shotReference.posZ);

        ProjectileInfo projectileInfo = projectile instanceof CustomProjectileEntity
                ? ((CustomProjectileEntity) projectile).projectileInfo
                : null;
        List<ProjectileBehaviour> instanceBehaviors = projectile instanceof ICustomProjectileEntity_InstanceModificationMixin
                ? new ArrayList<>(((ICustomProjectileEntity_InstanceModificationMixin) projectile).lycanitesTweaks$getAllBehaviors())
                : new ArrayList<>();

        if(projectileInfo != null) {
            if("spread".equals(this.projectilePattern)) {
                for(int i = 0; i < this.count; i++) {
                    float yaw = (float) (shotReference.rotationYaw + (this.spreadX * random.nextDouble()) - (this.spreadX / 2));
                    float pitch = (float) (shotReference.rotationPitch + (this.spreadY * random.nextDouble()) - (this.spreadY / 2));

                    BaseProjectileEntity childProjectile;
                    if(i == 0) {
                        childProjectile = projectile;
                    }
                    else {
                        childProjectile = this.createChildProjectile(projectileInfo, shooter, world, firePos, instanceBehaviors);
                    }

                    this.fireInitialShoot(projectile, world, target);
                    this.shootProjectile(childProjectile, pitch, yaw);
                    if(i != 0) world.spawnEntity(childProjectile);
                }
            }
            // TODO Recreate with fire projectiles behavior
            else if("rapidfire".equals(this.projectilePattern) && target != null) {
                List<BaseProjectileEntity> childProjectiles = new ArrayList<>(LycanitesEntityUtil.createRapidFireProjectile(projectile, projectileInfo));

                for(BaseProjectileEntity childProjectile : childProjectiles) {
                    this.resetInitShoot(projectile);
                    this.shootRapidfire(childProjectile, world, target, firePos);
                    world.spawnEntity(childProjectile);
                }

                projectile.setDead(); // Stupid
            }
            else if("ring".equals(this.projectilePattern)) {
                double angle = this.ringRange / this.count;
                for(int i = 0; i < this.count; i++) {
                    float yaw = (float) (shotReference.rotationYaw + (angle * i) - (this.ringRange / 2));

                    BaseProjectileEntity childProjectile;
                    if(i == 0) {
                        childProjectile = projectile;
                    }
                    else {
                        childProjectile = this.createChildProjectile(projectileInfo, shooter, world, firePos, instanceBehaviors);
                    }

                    this.fireInitialShoot(projectile, world, target);
                    this.shootProjectile(childProjectile, shotReference.rotationPitch, yaw);
                    if(i != 0) world.spawnEntity(childProjectile);
                }
            }
            else if("ringwave".equals(this.projectilePattern)) {
                for(int row = (int) -this.spreadY; row <= this.spreadY; row++) {
                    for (int i = 0; i < this.count; i++) {
                        double angle = (this.ringRange / this.count) * i;

                        BaseProjectileEntity childProjectile;
                        if(i == 0 && row == 0) {
                            childProjectile = projectile;
                        }
                        else {
                            childProjectile = this.createChildProjectile(projectileInfo, shooter, world, firePos, instanceBehaviors);
                            childProjectile.posY += this.spreadX * row;
                        }

                        this.fireInitialShoot(projectile, world, target);
                        this.shootWave(childProjectile, target, firePos, angle);
                        if(i != 0 || row != 0) world.spawnEntity(childProjectile);
                    }
                }
            }
            else if("overhead".equals(this.projectilePattern) && target != null) {
                this.resetInitShoot(projectile);
                this.shootOverhead(projectile, world, target);
                if(projectile.getLaunchSound() != null) {
                    projectile.playSound(projectile.getLaunchSound(), 1.0F, 1.0F / (random.nextFloat() * 0.4F + 0.8F));
                }
            }
            else {
                if(shooter instanceof BaseCreatureEntity) {
                    BaseCreatureEntity creature = (BaseCreatureEntity) shooter;

                    this.resetInitShoot(projectile);
                    this.shootBasicLycanites(projectile, target, 0, creature);
                }
                else if(shooter != null) {
                    projectile.setProjectileScale(this.scale);
                    this.resetInitShoot(projectile);
                    projectile.shoot(shooter, shooter.rotationPitch, shooter.rotationYaw, 0, this.scale, this.inaccuracy);
                }
            }
        }
    }

    private void resetInitShoot(BaseProjectileEntity projectile) {
        // Reset motion
        projectile.motionX = 0;
        projectile.motionY = 0;
        projectile.motionZ = 0;
    }

    private void shootBasicLycanites(BaseProjectileEntity projectile, EntityLivingBase target, double angle, BaseCreatureEntity creature) {
        projectile.posY -= (creature.height / 4.0D);
//        projectile.posX += offset.x * creature.sizeScale;
//        projectile.posY -= (creature.height / 4.0D) + (offset.y * creature.sizeScale);
//        projectile.posZ += offset.z * creature.sizeScale;
        projectile.setProjectileScale(this.scale);

        double distanceX;
        double distanceY;
        double distanceZ;

        if (target != null) {
            double targetX = target.posX - creature.posX;
            double targetZ = target.posZ - creature.posZ;

            distanceX = targetX * Math.cos(angle) - targetZ * Math.sin(angle);
            distanceY = target.getEntityBoundingBox().minY + (target.height * 0.5D) - projectile.posY;
            distanceZ = targetX * Math.sin(angle) + targetZ * Math.cos(angle);
        } else {
            Vec3d facing = creature.getFacingPositionDouble(creature.posX, creature.posY, creature.posZ, 0, angle);
            distanceX = facing.x - creature.posX;
            distanceY = 0.0D;
            distanceZ = facing.z - creature.posZ;
        }

        projectile.shoot(distanceX, distanceY, distanceZ, this.velocity, this.inaccuracy);
    }

    private void shootProjectile(BaseProjectileEntity projectile, float pitch, float yaw) {
        projectile.setProjectileScale(this.scale);
        projectile.shoot(projectile.getThrower() == null ? projectile : projectile.getThrower(), pitch, yaw, 0, this.velocity, this.inaccuracy);
    }

    private void shootWave(BaseProjectileEntity projectile, EntityLivingBase target, Vec3d firePos, double angle) {
        double distanceX;
        double distanceY;
        double distanceZ;

        if (target != null) {
            double targetX = target.posX - firePos.x;
            double targetZ = target.posZ - firePos.z;

            distanceX = targetX * Math.cos(angle) - targetZ * Math.sin(angle);
            distanceY = target.getEntityBoundingBox().minY + (target.height * 0.5D) - projectile.posY;
            distanceZ = targetX * Math.sin(angle) + targetZ * Math.cos(angle);
        } else {
            Vec3d facing = getFacingPositionDouble(firePos.x, firePos.y, firePos.z, 0F, angle);
            distanceX = facing.x - firePos.x;
            distanceY = 0.0D;
            distanceZ = facing.z - firePos.z;
        }
        projectile.shoot(distanceX, distanceY, distanceZ, this.velocity, this.inaccuracy);
    }

    private void shootRapidfire(BaseProjectileEntity projectile, World world, EntityLivingBase target, Vec3d firePos) {
        float offset = world.rand.nextFloat() - 0.5F;
        double dx = target.posX - firePos.x + offset;
        double dy = target.posY + target.getEyeHeight() - 1.1D - projectile.posY + offset;
        double dz = target.posZ - firePos.z + offset;
        double arc = MathHelper.sqrt(dx * dx + dz * dz) * 0.2D;

        projectile.shoot(dx, dy + arc, dz, this.velocity, this.inaccuracy);
    }

    private void shootOverhead(BaseProjectileEntity projectile, World world, EntityLivingBase target) {
        projectile.setProjectileScale(this.scale);
        projectile.shoot(0, -1, 0, this.velocity, this.inaccuracy);
        projectile.setPosition(target.getPosition().getX() + 0.5D, target.getPosition().getY() + target.height + this.spreadY + (world.rand.nextDouble() * this.spreadX), target.getPosition().getZ() + 0.5D);
    }

    private BaseProjectileEntity createChildProjectile(ProjectileInfo projectileInfo, EntityLivingBase shooter, World world, Vec3d firePos, List<ProjectileBehaviour> instanceBehaviors) {
        BaseProjectileEntity childProjectile = shooter != null
                ? projectileInfo.createProjectile(world, shooter)
                : projectileInfo.createProjectile(world, firePos.x, firePos.y, firePos.z);

        if(childProjectile instanceof ICustomProjectileEntity_InstanceModificationMixin) {
            for(ProjectileBehaviour behaviour : instanceBehaviors) {
                if(!(behaviour instanceof InstanceBehaviourInitialShot)) ((ICustomProjectileEntity_InstanceModificationMixin) childProjectile).lycanitesTweaks$addBehavior(behaviour);
            }
        }
        return childProjectile;
    }

    private void fireInitialShoot(BaseProjectileEntity projectile, World world, EntityLivingBase target) {
        this.resetInitShoot(projectile);
        // Fire additional behaviors and avoid looping
        if(projectile instanceof ICustomProjectileEntity_InstanceModificationMixin) {
            ICustomProjectileEntity_InstanceModificationMixin modifiableProjectile = (ICustomProjectileEntity_InstanceModificationMixin) projectile;
            for(ProjectileBehaviour behaviour : modifiableProjectile.lycanitesTweaks$getAllBehaviors()) {
                if(behaviour instanceof AdditionalProjectileBehaviour && !(behaviour instanceof InstanceBehaviourInitialShot)) {
                    ((AdditionalProjectileBehaviour) behaviour).onInitialShoot(projectile, world, target);
                }
            }
        }
        for(AdditionalProjectileBehaviour projectileBehaviour : ICustomProjectileEntity_InstanceModificationMixin.getOnInitialShootFireList(projectile).stream().filter(behaviour -> !(behaviour instanceof InstanceBehaviourInitialShot)).collect(Collectors.toList())) {
            projectileBehaviour.onInitialShoot(projectile, world, target);
        }
    }

    protected static Vec3d getFacingPositionDouble(double x, double y, double z, double distance, double angle) {
        if(distance == 0) {
            distance = 1;
        }
        angle = Math.toRadians(angle);
        double xAmount = -Math.sin(angle);
        double zAmount = Math.cos(angle);
        return new Vec3d(x + (distance * xAmount), y, z + (distance * zAmount));
    }
}

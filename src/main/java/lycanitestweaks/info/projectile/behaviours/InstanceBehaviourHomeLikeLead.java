package lycanitestweaks.info.projectile.behaviours;

import com.google.gson.JsonObject;
import com.lycanitesmobs.core.entity.BaseProjectileEntity;

/** Homing projectile behavior based on the Vanilla Lead **/
public class InstanceBehaviourHomeLikeLead extends InstanceBehaviourHomeOnEntity {

    // Vanilla lead starts pulling at 6.0 blocks
    protected double pullStartDistance = 6.0D;
    // Vanilla lead acceleration constant is 0.4D
    protected double force = 0.4D;

    private boolean outsideBounds = false;

    public InstanceBehaviourHomeLikeLead setPullStart(double startDistance) {
        this.pullStartDistance = startDistance;
        return this;
    }

    public InstanceBehaviourHomeLikeLead setForce(double force) {
        this.force = force;
        return this;
    }

    @Override
    public void loadFromJSON(JsonObject json) {
        super.loadFromJSON(json);

        if(json.has("pullStartDistance"))
            this.pullStartDistance = json.get("pullStartDistance").getAsDouble();
        if(json.has("force"))
            this.force = json.get("force").getAsDouble();
    }

    @Override
    protected void headTowardsTarget(BaseProjectileEntity projectile) {
        applyLeadPull(projectile);
    }

    /** {@link net.minecraft.entity.EntityCreature#updateLeashedState()} **/
    protected void applyLeadPull(BaseProjectileEntity projectile) {
        if(this.target == null || !this.target.isEntityAlive()) return;
        double distance = projectile.getDistance(this.target);
        if (distance > this.pullStartDistance && distance > 0.0001D) {
            double d0 = (this.target.posX - projectile.posX) / distance;
            double d1 = (this.target.posY - projectile.posY) / distance;
            double d2 = (this.target.posZ - projectile.posZ) / distance;

            projectile.motionX += d0 * Math.abs(d0) * this.force;
            projectile.motionY += d1 * Math.abs(d1) * this.force;
            projectile.motionZ += d2 * Math.abs(d2) * this.force;

            collideWithNearbySiblings(projectile);

            projectile.velocityChanged = true;
            this.outsideBounds = true;
        }
        else {
            // Apply "fling" once
            if(this.outsideBounds) super.headTowardsTarget(projectile);
            this.outsideBounds = false;
        }
    }
}

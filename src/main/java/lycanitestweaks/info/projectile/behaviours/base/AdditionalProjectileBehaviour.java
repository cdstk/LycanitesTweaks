package lycanitestweaks.info.projectile.behaviours.base;

import com.google.gson.JsonObject;
import com.lycanitesmobs.core.entity.BaseProjectileEntity;
import com.lycanitesmobs.core.info.projectile.behaviours.ProjectileBehaviour;
import lycanitestweaks.LycanitesTweaks;
import lycanitestweaks.info.projectile.behaviours.InstanceBehaviourForcePull;
import lycanitestweaks.info.projectile.behaviours.InstanceBehaviourInitialShot;
import lycanitestweaks.info.projectile.behaviours.InstanceBehaviourStatsOverride;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.world.World;

import javax.annotation.Nullable;

public abstract class AdditionalProjectileBehaviour extends ProjectileBehaviour {

    private final static String FORCE_PULL = LycanitesTweaks.MODID + ":forcePull";
    private final static String INITIAL_SHOT = LycanitesTweaks.MODID + ":initialShot";
    private final static String STATS_OVERRIDE = LycanitesTweaks.MODID + ":statsOverride";

    // TODO Move others added to here
    public static ProjectileBehaviour createFromJSON(JsonObject json) {
        String type = json.get("type").getAsString();
        ProjectileBehaviour projectileBehaviour = null;

        if(FORCE_PULL.equals(type)) {
            projectileBehaviour = new InstanceBehaviourForcePull();
        }
        else if(INITIAL_SHOT.equals(type)) {
            projectileBehaviour = new InstanceBehaviourInitialShot();
        }
        else if(STATS_OVERRIDE.equals(type)) {
            projectileBehaviour = new InstanceBehaviourStatsOverride();
        }

        if(projectileBehaviour == null) {
            return null;
        }

        projectileBehaviour.type = type;
        projectileBehaviour.loadFromJSON(json);

        return projectileBehaviour;
    }

    public void onInitialShoot(BaseProjectileEntity projectile, World world, @Nullable EntityLivingBase target) {}
}

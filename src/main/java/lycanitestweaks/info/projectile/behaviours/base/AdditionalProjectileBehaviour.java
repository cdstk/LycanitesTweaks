package lycanitestweaks.info.projectile.behaviours.base;

import com.google.gson.JsonObject;
import com.lycanitesmobs.core.entity.BaseProjectileEntity;
import com.lycanitesmobs.core.info.projectile.behaviours.ProjectileBehaviour;
import lycanitestweaks.LycanitesTweaks;
import lycanitestweaks.info.projectile.behaviours.InstanceBehaviourForcePull;
import lycanitestweaks.info.projectile.behaviours.InstanceBehaviourHomeLikeLead;
import lycanitestweaks.info.projectile.behaviours.InstanceBehaviourHomeOnEntity;
import lycanitestweaks.info.projectile.behaviours.InstanceBehaviourInitialShot;
import lycanitestweaks.info.projectile.behaviours.InstanceBehaviourStatsOverride;
import lycanitestweaks.info.projectile.behaviours.InstanceBehaviourTriggerPotions;
import lycanitestweaks.info.projectile.behaviours.ProjectileBehaviorDrainEffect;
import lycanitestweaks.info.projectile.behaviours.ProjectileBehaviourAdvancedFireProjectiles;
import lycanitestweaks.info.projectile.behaviours.ProjectileBehaviourAdvancedSummon;
import lycanitestweaks.info.projectile.behaviours.ProjectileBehaviourTargetedForce;
import lycanitestweaks.info.projectile.behaviours.ProjectileBehaviourTryToDamageMinion;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.world.World;

import javax.annotation.Nullable;

public abstract class AdditionalProjectileBehaviour extends ProjectileBehaviour {

    // Per Instance Supported
    private final static String FORCE_PULL = LycanitesTweaks.MODID + ":forcePull";
    private final static String LEAD_FORCE = LycanitesTweaks.MODID + ":homeLikeLead";
    private final static String HOME_FORCE = LycanitesTweaks.MODID + ":homeOnTarget";
    private final static String INITIAL_SHOT = LycanitesTweaks.MODID + ":initialShot";
    private final static String STATS_OVERRIDE = LycanitesTweaks.MODID + ":statsOverride";
    private final static String TRIGGER_POTIONS = LycanitesTweaks.MODID + ":triggerPotions";

    // All Instances Only
    private final static String ADVANCED_FIRE_PROJECTILES = LycanitesTweaks.MODID + ":advancedFireProjectiles";
    private final static String ADVANCED_SUMMON = LycanitesTweaks.MODID + ":advancedSummon";
    private final static String DRAIN_EFFECT = LycanitesTweaks.MODID + ":drainEffect";
    private final static String TARGETED_FORCE = LycanitesTweaks.MODID + ":targetedForce";
    private final static String TRY_DAMAGE_MINION = LycanitesTweaks.MODID + ":tryToDamageMinion";

    public static ProjectileBehaviour createFromJSON(JsonObject json) {
        String type = json.get("type").getAsString();
        ProjectileBehaviour projectileBehaviour = null;

        // TODO Replace with class lookup like entities
        switch (type) {
            case FORCE_PULL: projectileBehaviour = new InstanceBehaviourForcePull(); break;
            case LEAD_FORCE: projectileBehaviour = new InstanceBehaviourHomeLikeLead(); break;
            case HOME_FORCE: projectileBehaviour = new InstanceBehaviourHomeOnEntity(); break;
            case INITIAL_SHOT: projectileBehaviour = new InstanceBehaviourInitialShot(); break;
            case STATS_OVERRIDE: projectileBehaviour = new InstanceBehaviourStatsOverride(); break;
            case TRIGGER_POTIONS: projectileBehaviour = new InstanceBehaviourTriggerPotions(); break;
            case ADVANCED_FIRE_PROJECTILES: projectileBehaviour = new ProjectileBehaviourAdvancedFireProjectiles(); break;
            case ADVANCED_SUMMON: projectileBehaviour = new ProjectileBehaviourAdvancedSummon(); break;
            case DRAIN_EFFECT: projectileBehaviour = new ProjectileBehaviorDrainEffect(); break;
            case TARGETED_FORCE: projectileBehaviour = new ProjectileBehaviourTargetedForce(); break;
            case TRY_DAMAGE_MINION: projectileBehaviour = new ProjectileBehaviourTryToDamageMinion(); break;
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

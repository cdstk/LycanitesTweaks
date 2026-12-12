package lycanitestweaks.mixin.lycanitestweakscore.assetload;

import com.google.gson.JsonObject;
import com.lycanitesmobs.core.entity.BaseProjectileEntity;
import com.lycanitesmobs.core.info.projectile.behaviours.ProjectileBehaviour;
import com.lycanitesmobs.core.info.projectile.behaviours.ProjectileBehaviourExplosion;
import lycanitestweaks.LycanitesTweaks;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.projectile.EntityThrowable;
import net.minecraft.world.World;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyArg;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(ProjectileBehaviourExplosion.class)
public abstract class ProjectileBehaviourExplosion_ConfigMixin extends ProjectileBehaviour {

    @Unique
    private static final String EXPLODER_JSON = LycanitesTweaks.MODID + ":exploderCredit";

    @Unique
    private String lycanitesTweaks$exploder = null;
    @Unique
    private EntityLivingBase lycanitesTweaks$victim = null;

    @Inject(
            method = "loadFromJSON",
            at = @At("TAIL"),
            remap = false
    )
    private void lycanitesTweaks_lycanitesMobsProjectileBehaviourExplosion_loadFromJSONAdditional(JsonObject json, CallbackInfo ci){
        if(json.has(EXPLODER_JSON))
            this.lycanitesTweaks$exploder = json.get(EXPLODER_JSON).getAsString();
    }

    @ModifyArg(
            method = "onProjectileImpact",
            at = @At(value = "INVOKE", target = "Lnet/minecraft/world/World;newExplosion(Lnet/minecraft/entity/Entity;DDDFZZ)Lnet/minecraft/world/Explosion;")
    )
    private Entity lycanitesTweaks_lycanitesMobsProjectileBehaviourExplosion_onProjectileImpactAdditional(Entity entityIn){
        if(this.lycanitesTweaks$victim != null) return this.lycanitesTweaks$victim;
        if("attacker".equals(this.lycanitesTweaks$exploder)) {
            if(entityIn instanceof EntityThrowable) {
                EntityThrowable projectile = (EntityThrowable) entityIn;
                if(projectile.getThrower() != null)
                    return projectile.getThrower();
            }
        }
        return entityIn;
    }

    @Unique
    @Override
    public void onProjectileDamage(BaseProjectileEntity projectile, World world, EntityLivingBase target, float damage) {
        if(world.isRemote) return;

        if("victim".equals(this.lycanitesTweaks$exploder)) {
            this.lycanitesTweaks$victim = target;
        }
    }
}

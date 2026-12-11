package lycanitestweaks.mixin.lycanitestweakscore.assetload.use;

import com.lycanitesmobs.core.entity.BaseProjectileEntity;
import com.lycanitesmobs.core.info.projectile.behaviours.ProjectileBehaviourFireProjectiles;
import lycanitestweaks.util.ICustomProjectileEntity_InstanceModificationMixin;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(ProjectileBehaviourFireProjectiles.class)
public abstract class ProjectileBehaviourFireProjectiles_ConfigMixin {

    @Inject(
            method = "createProjectile",
            at = @At(value = "INVOKE", target = "Lnet/minecraft/world/World;spawnEntity(Lnet/minecraft/entity/Entity;)Z")
    )
    private void lycanitesTweaks_lycanitesMobsProjectileBehaviourFireProjectiles_createProjectileModifiableConfig(BaseProjectileEntity projectile, CallbackInfoReturnable<BaseProjectileEntity> cir){
        ICustomProjectileEntity_InstanceModificationMixin.initProjectileModifications(
                projectile,
                projectile.getEntityWorld(),
                null,
                null
        );
    }
}

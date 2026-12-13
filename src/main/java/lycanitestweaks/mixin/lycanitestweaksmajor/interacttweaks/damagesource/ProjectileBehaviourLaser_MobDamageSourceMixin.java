package lycanitestweaks.mixin.lycanitestweaksmajor.interacttweaks.damagesource;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import com.lycanitesmobs.core.entity.BaseProjectileEntity;
import com.lycanitesmobs.core.info.projectile.behaviours.ProjectileBehaviourLaser;
import lycanitestweaks.util.DamageSources;
import net.minecraft.util.DamageSource;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(ProjectileBehaviourLaser.class)
public abstract class ProjectileBehaviourLaser_MobDamageSourceMixin {

    @ModifyExpressionValue(
            method = "updateDamage",
            at = @At(value = "INVOKE", target = "Lnet/minecraft/util/DamageSource;causeThrownDamage(Lnet/minecraft/entity/Entity;Lnet/minecraft/entity/Entity;)Lnet/minecraft/util/DamageSource;")
    )
    private DamageSource lycanitesTweaks_lycanitesMobsProjectileBehaviourLaser_updateDamageTypeMob(DamageSource original, BaseProjectileEntity projectile){
        DamageSource replace = DamageSources.causeMobProjectileDamage(original.getImmediateSource(), original.getTrueSource());
        if(original.isUnblockable()) replace.setDamageBypassesArmor();
        if(original.isDamageAbsolute()) replace.setDamageIsAbsolute();

        return replace;
    }
}

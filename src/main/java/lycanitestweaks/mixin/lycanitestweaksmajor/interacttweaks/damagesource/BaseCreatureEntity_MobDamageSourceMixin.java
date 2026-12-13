package lycanitestweaks.mixin.lycanitestweaksmajor.interacttweaks.damagesource;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import com.llamalad7.mixinextras.sugar.Local;
import com.lycanitesmobs.core.entity.BaseCreatureEntity;
import lycanitestweaks.util.DamageSources;
import net.minecraft.entity.projectile.EntityThrowable;
import net.minecraft.util.DamageSource;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(BaseCreatureEntity.class)
public abstract class BaseCreatureEntity_MobDamageSourceMixin {

    @ModifyExpressionValue(
            method = "doRangedDamage",
            at = @At(value = "INVOKE", target = "Lnet/minecraft/util/DamageSource;causeThrownDamage(Lnet/minecraft/entity/Entity;Lnet/minecraft/entity/Entity;)Lnet/minecraft/util/DamageSource;")
    )
    private DamageSource lycanitesTweaks_lycanitesMobsBaseCreatureEntity_doRangedDamageTypeMob(DamageSource original, @Local(argsOnly = true) EntityThrowable projectile){
        DamageSource replace = DamageSources.causeMobProjectileDamage(original.getImmediateSource(), original.getTrueSource());
        if(original.isUnblockable()) replace.setDamageBypassesArmor();
        if(original.isDamageAbsolute()) replace.setDamageIsAbsolute();

        return replace;
    }
}

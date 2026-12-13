package lycanitestweaks.mixin.lycanitesmobspatches.pierceiframes;

import com.llamalad7.mixinextras.expression.Definition;
import com.llamalad7.mixinextras.expression.Expression;
import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import com.llamalad7.mixinextras.sugar.Local;
import com.lycanitesmobs.core.entity.BaseProjectileEntity;
import com.lycanitesmobs.core.info.projectile.behaviours.ProjectileBehaviourLaser;
import lycanitestweaks.util.DamageSources;
import net.minecraft.entity.Entity;
import net.minecraft.util.DamageSource;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyArgs;
import org.spongepowered.asm.mixin.injection.Redirect;
import org.spongepowered.asm.mixin.injection.invoke.arg.Args;

@Mixin(ProjectileBehaviourLaser.class)
public abstract class ProjectileBehaviourLaser_PierceIFramesMixin {

    @Definition(id = "pierceDamage", local = @Local(type = double.class, name = "pierceDamage"))
    @Expression("? <= pierceDamage")
    @ModifyExpressionValue(
            method = "updateDamage",
            at = @At("MIXINEXTRAS:EXPRESSION"),
            remap = false
    )
    private boolean lycanitesTweaks_lycanitesMobsProjectileBehaviourLaser_updateDamageRedirectToSingleAttack(boolean isMaxPierce){
        return true;
    }

    @Redirect(
            method = "updateDamage",
            at = @At(value = "INVOKE", target = "Lnet/minecraft/util/DamageSource;setDamageBypassesArmor()Lnet/minecraft/util/DamageSource;", ordinal = 0)
    )
    private DamageSource lycanitesTweaks_lycanitesMobsProjectileBehaviourLaser_attackEntityAsMobDamageSourceUnmodifiedArmor(DamageSource instance){
        return instance;
    }

    @Redirect(
            method = "updateDamage",
            at = @At(value = "INVOKE", target = "Lnet/minecraft/util/DamageSource;setDamageIsAbsolute()Lnet/minecraft/util/DamageSource;", ordinal = 0)
    )
    private DamageSource lycanitesTweaks_lycanitesMobsProjectileBehaviourLaser_attackEntityAsMobDamageSourceUnmodifiedAbsolute(DamageSource instance){
        return instance;
    }

    @ModifyArgs(
            method = "updateDamage",
            at = @At(value = "INVOKE", target = "Lnet/minecraft/entity/Entity;attackEntityFrom(Lnet/minecraft/util/DamageSource;F)Z", ordinal = 0)
    )
    private void lycanitesTweaks_lycanitesMobsProjectileBehaviourLaser_updateDamageRehandlePierceAttack(Args args, @Local(argsOnly = true) BaseProjectileEntity projectile, @Local(argsOnly = true) Entity target, @Local(name = "pierceDamage") double pierceDamage){
        DamageSources.rehandleLycanitesPierce(target, projectile, args.get(0), args.get(1), pierceDamage);
    }
}

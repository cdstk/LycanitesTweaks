package lycanitestweaks.mixin.lycanitesmobspatches.pierceiframes;

import com.llamalad7.mixinextras.expression.Definition;
import com.llamalad7.mixinextras.expression.Expression;
import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import com.llamalad7.mixinextras.sugar.Local;
import com.lycanitesmobs.core.entity.BaseProjectileEntity;
import lycanitestweaks.util.DamageSources;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.projectile.EntityThrowable;
import net.minecraft.util.DamageSource;
import net.minecraft.world.World;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyArgs;
import org.spongepowered.asm.mixin.injection.Redirect;
import org.spongepowered.asm.mixin.injection.invoke.arg.Args;

@Mixin(BaseProjectileEntity.class)
public abstract class BaseProjectileEntity_PierceIFramesMixin extends EntityThrowable {

    public BaseProjectileEntity_PierceIFramesMixin(World world) {
        super(world);
    }

    @Definition(id = "pierceDamage", local = @Local(type = double.class, name = "pierceDamage"))
    @Expression("? <= pierceDamage")
    @ModifyExpressionValue(
            method = "onImpact",
            at = @At("MIXINEXTRAS:EXPRESSION")
    )
    private boolean lycanitesTweaks_lycanitesMobsBaseProjectileEntity_onImpactRedirectToSingleAttack(boolean isMaxPierce){
        return true;
    }

    @Redirect(
            method = "onImpact",
            at = @At(value = "INVOKE", target = "Lnet/minecraft/util/DamageSource;setDamageBypassesArmor()Lnet/minecraft/util/DamageSource;", ordinal = 0)
    )
    private DamageSource lycanitesTweaks_lycanitesMobsBaseProjectileEntity_doRangedDamageDamageSourceUnmodifiedArmor(DamageSource instance){
        return instance;
    }

    @Redirect(
            method = "onImpact",
            at = @At(value = "INVOKE", target = "Lnet/minecraft/util/DamageSource;setDamageIsAbsolute()Lnet/minecraft/util/DamageSource;", ordinal = 0)
    )
    private DamageSource lycanitesTweaks_lycanitesMobsBaseProjectileEntity_doRangedDamageDamageSourceUnmodifiedAbsolute(DamageSource instance){
        return instance;
    }

    @ModifyArgs(
            method = "onImpact",
            at = @At(value = "INVOKE", target = "Lnet/minecraft/entity/EntityLivingBase;attackEntityFrom(Lnet/minecraft/util/DamageSource;F)Z", ordinal = 0)
    )
    private void lycanitesTweaks_lycanitesMobsBaseProjectileEntity_onImpactRehandlePierceAttack(Args args, @Local EntityLivingBase target, @Local(name = "pierceDamage") double pierceDamage){
        DamageSources.rehandleLycanitesPierce(target, this, args.get(0), args.get(1), pierceDamage);
    }
}

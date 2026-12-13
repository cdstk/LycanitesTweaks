package lycanitestweaks.mixin.lycanitesmobspatches.pierceiframes;

import com.llamalad7.mixinextras.expression.Definition;
import com.llamalad7.mixinextras.expression.Expression;
import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import com.llamalad7.mixinextras.sugar.Local;
import com.lycanitesmobs.core.entity.BaseProjectileEntity;
import com.lycanitesmobs.core.entity.EntityProjectileLaser;
import lycanitestweaks.util.DamageSources;
import net.minecraft.entity.Entity;
import net.minecraft.util.DamageSource;
import net.minecraft.world.World;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyArgs;
import org.spongepowered.asm.mixin.injection.Redirect;
import org.spongepowered.asm.mixin.injection.invoke.arg.Args;

@Mixin(EntityProjectileLaser.class)
public abstract class EntityProjectileLaser_PierceIFramesMixin extends BaseProjectileEntity {

    public EntityProjectileLaser_PierceIFramesMixin(World world) {
        super(world);
    }

    @Definition(id = "pierceDamage", local = @Local(type = double.class, name = "pierceDamage"))
    @Expression("? <= pierceDamage")
    @ModifyExpressionValue(
            method = "updateDamage",
            at = @At("MIXINEXTRAS:EXPRESSION"),
            remap = false
    )
    private boolean lycanitesTweaks_lycanitesMobsEntityProjectileLaser_updateDamageRedirectToSingleAttack(boolean isMaxPierce){
        return true;
    }

    @Redirect(
            method = "updateDamage",
            at = @At(value = "INVOKE", target = "Lnet/minecraft/util/DamageSource;setDamageBypassesArmor()Lnet/minecraft/util/DamageSource;", ordinal = 0)
    )
    private DamageSource lycanitesTweaks_lycanitesMobsEntityProjectileLaser_attackEntityAsMobDamageSourceUnmodifiedArmor(DamageSource instance){
        return instance;
    }

    @Redirect(
            method = "updateDamage",
            at = @At(value = "INVOKE", target = "Lnet/minecraft/util/DamageSource;setDamageIsAbsolute()Lnet/minecraft/util/DamageSource;", ordinal = 0)
    )
    private DamageSource lycanitesTweaks_lycanitesMobsEntityProjectileLaser_attackEntityAsMobDamageSourceUnmodifiedAbsolute(DamageSource instance){
        return instance;
    }

    @ModifyArgs(
            method = "updateDamage",
            at = @At(value = "INVOKE", target = "Lnet/minecraft/entity/Entity;attackEntityFrom(Lnet/minecraft/util/DamageSource;F)Z", ordinal = 0)
    )
    private void lycanitesTweaks_lycanitesMobsEntityProjectileLaser_updateDamageRehandlePierceAttack(Args args, @Local(argsOnly = true) Entity target, @Local(name = "pierceDamage") double pierceDamage){
        DamageSources.rehandleLycanitesPierce(target, this, args.get(0), args.get(1), pierceDamage);
    }
}

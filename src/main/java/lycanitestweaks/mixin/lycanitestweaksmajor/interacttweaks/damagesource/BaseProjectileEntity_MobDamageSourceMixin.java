package lycanitestweaks.mixin.lycanitestweaksmajor.interacttweaks.damagesource;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import com.lycanitesmobs.core.entity.BaseProjectileEntity;
import lycanitestweaks.util.DamageSources;
import net.minecraft.entity.projectile.EntityThrowable;
import net.minecraft.util.DamageSource;
import net.minecraft.world.World;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(BaseProjectileEntity.class)
public abstract class BaseProjectileEntity_MobDamageSourceMixin extends EntityThrowable {

    public BaseProjectileEntity_MobDamageSourceMixin(World world) {
        super(world);
    }

    @ModifyExpressionValue(
            method = "onImpact",
            at = @At(value = "INVOKE", target = "Lnet/minecraft/util/DamageSource;causeThrownDamage(Lnet/minecraft/entity/Entity;Lnet/minecraft/entity/Entity;)Lnet/minecraft/util/DamageSource;")
    )
    private DamageSource lycanitesTweaks_lycanitesMobsBaseProjectileEntity_onImpactTypeMob(DamageSource original){
        DamageSource replace = DamageSources.causeMobProjectileDamage(original.getImmediateSource(), original.getTrueSource());
        if(original.isUnblockable()) replace.setDamageBypassesArmor();
        if(original.isDamageAbsolute()) replace.setDamageIsAbsolute();

        return replace;
    }
}

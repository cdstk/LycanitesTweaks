package lycanitestweaks.mixin.lycanitesmobspatches.core;

import com.llamalad7.mixinextras.sugar.Local;
import com.lycanitesmobs.core.entity.BaseCreatureEntity;
import com.lycanitesmobs.core.entity.BaseProjectileEntity;
import com.lycanitesmobs.core.entity.goals.BaseGoal;
import com.lycanitesmobs.core.entity.goals.actions.abilities.FireProjectilesGoal;
import net.minecraft.entity.Entity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyArgs;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.invoke.arg.Args;

@Mixin(FireProjectilesGoal.class)
public abstract class FireProjectilesGoal_OverheadOffsetMixin extends BaseGoal {

    public FireProjectilesGoal_OverheadOffsetMixin(BaseCreatureEntity setHost) {
        super(setHost);
    }

    @ModifyArgs(
            method = "fireProjectileOverhead",
            at = @At(value = "INVOKE", target = "Lcom/lycanitesmobs/core/entity/BaseProjectileEntity;setPosition(DDD)V")
    )
    public void lycanitesTweaks_lycanitesMobsFireProjectilesGoal_fireProjectileOverhead(Args args, @Local Entity target){
        args.set(0, args.<Double>get(0) + 0.5);
        args.set(1, args.<Double>get(1) + target.height - 1.8F); // Use height and adjust for hardcoded
        args.set(2, args.<Double>get(2) + 0.5);
    }

    @Inject(
            method = "fireProjectileOverhead",
            at = @At("TAIL"),
            remap = false
    )
    private void lycanitesTweaks_lycanitesMobsFireProjectilesGoal_fireProjectileOverheadSoundEffect(BaseProjectileEntity projectile, CallbackInfo ci){
        if(projectile.getLaunchSound() != null) {
            projectile.playSound(projectile.getLaunchSound(), 1.0F, 1.0F / (this.host.getRNG().nextFloat() * 0.4F + 0.8F));
        }
    }
}

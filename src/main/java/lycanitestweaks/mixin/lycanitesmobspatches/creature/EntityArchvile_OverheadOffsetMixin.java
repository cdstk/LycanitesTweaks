package lycanitestweaks.mixin.lycanitesmobspatches.creature;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import com.llamalad7.mixinextras.sugar.Local;
import com.lycanitesmobs.core.entity.BaseProjectileEntity;
import com.lycanitesmobs.core.entity.TameableCreatureEntity;
import com.lycanitesmobs.core.entity.creature.EntityArchvile;
import net.minecraft.entity.Entity;
import net.minecraft.world.World;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyArgs;
import org.spongepowered.asm.mixin.injection.invoke.arg.Args;

@Mixin(EntityArchvile.class)
public abstract class EntityArchvile_OverheadOffsetMixin extends TameableCreatureEntity {

    public EntityArchvile_OverheadOffsetMixin(World world) {
        super(world);
    }

    @ModifyArgs(
            method = "attackRanged",
            at = @At(value = "INVOKE", target = "Lcom/lycanitesmobs/core/entity/BaseProjectileEntity;setPosition(DDD)V")
    )
    public void lycanitesTweaks_lycanitesMobsEntityArchvile_attackRanged(Args args, @Local Entity target){
        args.set(0, args.<Double>get(0) + 0.5);
        args.set(1, args.<Double>get(1) + target.height - 1.8F); // Use height and adjust for hardcoded
        args.set(2, args.<Double>get(2) + 0.5);
    }

    @ModifyExpressionValue(
            method = "attackRanged",
            at = @At(value = "INVOKE", target = "Lnet/minecraft/world/World;spawnEntity(Lnet/minecraft/entity/Entity;)Z")
    )
    private boolean lycanitesTweaks_lycanitesMobsEntityArchvile_attackRangedSoundEffect(boolean original, @Local BaseProjectileEntity projectile){
        if(projectile.getLaunchSound() != null) {
            projectile.playSound(projectile.getLaunchSound(), 1.0F, 1.0F / (this.getRNG().nextFloat() * 0.4F + 0.8F));
        }
        return original;
    }
}

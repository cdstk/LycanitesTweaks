package lycanitestweaks.mixin.lycanitestweakscore.assetload;

import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import com.lycanitesmobs.core.entity.BaseProjectileEntity;
import com.lycanitesmobs.core.entity.CustomProjectileEntity;
import com.lycanitesmobs.core.info.projectile.behaviours.ProjectileBehaviour;
import lycanitestweaks.util.ICustomProjectileEntity_InstanceBonusMixin;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.util.ArrayList;
import java.util.List;

@Mixin(CustomProjectileEntity.class)
public abstract class CustomProjectileEntity_InstanceBonusMixin extends BaseProjectileEntity implements ICustomProjectileEntity_InstanceBonusMixin {

    @Unique
    private final List<ProjectileBehaviour> lycanitesTweaks$bonusBehaviours = new ArrayList<>();

    public CustomProjectileEntity_InstanceBonusMixin(World world) {
        super(world);
    }

    @Inject(
            method = "onUpdate",
            at = @At("TAIL")
    )
    private void lycanitesTweaks_lycanitesMobsCustomProjectileEntity_onUpdateInstanceBehaviors(CallbackInfo ci){
        for(ProjectileBehaviour behaviour : this.lycanitesTweaks$bonusBehaviours) {
            behaviour.onProjectileUpdate(this);
        }
    }

    @ModifyReturnValue(
            method = "canDamage",
            at = @At("RETURN"),
            remap = false
    )
    private boolean lycanitesTweaks_lycanitesMobsCustomProjectileEntity_canDamageInstanceBehaviors(boolean canDamage, EntityLivingBase targetEntity){
        for(ProjectileBehaviour behaviour : this.lycanitesTweaks$bonusBehaviours) {
            if(!behaviour.canDamage(this, this.getEntityWorld(), targetEntity, canDamage)) {
                return false;
            }
        }
        return canDamage;
    }

    @Inject(
            method = "onDamage",
            at = @At("TAIL"),
            remap = false
    )
    private void lycanitesTweaks_lycanitesMobsCustomProjectileEntity_onDamageInstanceBehaviors(EntityLivingBase target, float damage, boolean attackSuccess, CallbackInfo ci){
        if(attackSuccess) {
            for(ProjectileBehaviour behaviour : this.lycanitesTweaks$bonusBehaviours) {
                behaviour.onProjectileDamage(this, this.getEntityWorld(), target, damage);
            }
        }
    }

    @Inject(
            method = "onImpactComplete",
            at = @At("TAIL"),
            remap = false
    )
    private void lycanitesTweaks_lycanitesMobsCustomProjectileEntity_onImpactCompleteInstanceBehaviors(BlockPos impactPos, CallbackInfo ci){
        for(ProjectileBehaviour behaviour : this.lycanitesTweaks$bonusBehaviours) {
            behaviour.onProjectileImpact(this, this.getEntityWorld(), impactPos);
        }
    }

    @Unique
    public void lycanitesTweaks$addBehavior(ProjectileBehaviour behaviour) {
        this.lycanitesTweaks$bonusBehaviours.add(behaviour);
    }
}

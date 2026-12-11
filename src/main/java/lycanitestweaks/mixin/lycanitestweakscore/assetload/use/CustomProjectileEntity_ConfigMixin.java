package lycanitestweaks.mixin.lycanitestweakscore.assetload.use;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import com.lycanitesmobs.core.entity.BaseProjectileEntity;
import com.lycanitesmobs.core.entity.CustomProjectileEntity;
import com.lycanitesmobs.core.info.ElementInfo;
import com.lycanitesmobs.core.info.projectile.ProjectileInfo;
import com.lycanitesmobs.core.info.projectile.behaviours.ProjectileBehaviour;
import lycanitestweaks.util.ICustomProjectileEntity_InstanceModificationMixin;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyArgs;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.invoke.arg.Args;

import java.util.ArrayList;
import java.util.List;

@Mixin(CustomProjectileEntity.class)
public abstract class CustomProjectileEntity_ConfigMixin extends BaseProjectileEntity implements ICustomProjectileEntity_InstanceModificationMixin {

    @Shadow(remap = false) public ProjectileInfo projectileInfo;

    @Unique
    private final List<ProjectileBehaviour> lycanitesTweaks$instanceBehaviours = new ArrayList<>();
    @Unique
    private ProjectileInfo lycanitesTweaks$projectileInfoOverride = null;

    public CustomProjectileEntity_ConfigMixin(World world) {
        super(world);
    }

    @ModifyExpressionValue(
            method = "onUpdate",
            at = @At(value = "FIELD", target = "Lcom/lycanitesmobs/core/info/projectile/ProjectileInfo;behaviours:Ljava/util/List;", remap = false)
    )
    private List<ProjectileBehaviour> lycanitesTweaks_lycanitesMobsCustomProjectileEntity_onUpdateOverrideBehaviors(List<ProjectileBehaviour> behaviours){
        if(this.lycanitesTweaks$projectileInfoOverride != null) {
            return this.lycanitesTweaks$projectileInfoOverride.behaviours;
        }
        return behaviours;
    }

    @Inject(
            method = "onUpdate",
            at = @At("TAIL")
    )
    private void lycanitesTweaks_lycanitesMobsCustomProjectileEntity_onUpdateInstanceBehaviors(CallbackInfo ci){
        for(ProjectileBehaviour behaviour : this.lycanitesTweaks$instanceBehaviours) {
            behaviour.onProjectileUpdate(this);
        }
    }

    @ModifyExpressionValue(
            method = "canDamage",
            at = @At(value = "FIELD", target = "Lcom/lycanitesmobs/core/info/projectile/ProjectileInfo;behaviours:Ljava/util/List;"),
            remap = false
    )
    private List<ProjectileBehaviour> lycanitesTweaks_lycanitesMobsCustomProjectileEntity_canDamageOverrideBehaviors(List<ProjectileBehaviour> behaviours){
        if(this.lycanitesTweaks$projectileInfoOverride != null) {
            return this.lycanitesTweaks$projectileInfoOverride.behaviours;
        }
        return behaviours;
    }

    @ModifyReturnValue(
            method = "canDamage",
            at = @At("RETURN"),
            remap = false
    )
    private boolean lycanitesTweaks_lycanitesMobsCustomProjectileEntity_canDamageInstanceBehaviors(boolean canDamage, EntityLivingBase targetEntity){
        for(ProjectileBehaviour behaviour : this.lycanitesTweaks$instanceBehaviours) {
            if(!behaviour.canDamage(this, this.getEntityWorld(), targetEntity, canDamage)) {
                return false;
            }
        }
        return canDamage;
    }

    @ModifyExpressionValue(
            method = "shouldChannel",
            at = @At(value = "FIELD", target = "Lcom/lycanitesmobs/core/info/projectile/ProjectileInfo;behaviours:Ljava/util/List;"),
            remap = false
    )
    private List<ProjectileBehaviour> lycanitesTweaks_lycanitesMobsCustomProjectileEntity_shouldChannelOverrideBehaviors(List<ProjectileBehaviour> behaviours){
        if(this.lycanitesTweaks$projectileInfoOverride != null) {
            return this.lycanitesTweaks$projectileInfoOverride.behaviours;
        }
        return behaviours;
    }

    @ModifyExpressionValue(
            method = "onDamage",
            at = @At(value = "FIELD", target = "Lcom/lycanitesmobs/core/info/projectile/ProjectileInfo;elements:Ljava/util/List;"),
            remap = false
    )
    private List<ElementInfo> lycanitesTweaks_lycanitesMobsCustomProjectileEntity_onDamageOverrideElements(List<ElementInfo> elements){
        if(this.lycanitesTweaks$projectileInfoOverride != null) {
            return this.lycanitesTweaks$projectileInfoOverride.elements;
        }
        return elements;
    }

    @ModifyArgs(
            method = "onDamage",
            at = @At(value = "INVOKE", target = "Lcom/lycanitesmobs/core/info/ElementInfo;debuffEntity(Lnet/minecraft/entity/EntityLivingBase;II)V"),
            remap = false
    )
    private void lycanitesTweaks_lycanitesMobsCustomProjectileEntity_onDamageOverridePotions(Args args){
        if(this.lycanitesTweaks$projectileInfoOverride != null) {
            args.set(1, this.lycanitesTweaks$projectileInfoOverride.effectDuration * 20);
            args.set(2, this.lycanitesTweaks$projectileInfoOverride.effectAmplifier);
        }
    }

    @ModifyExpressionValue(
            method = "onDamage",
            at = @At(value = "FIELD", target = "Lcom/lycanitesmobs/core/info/projectile/ProjectileInfo;behaviours:Ljava/util/List;"),
            remap = false
    )
    private List<ProjectileBehaviour> lycanitesTweaks_lycanitesMobsCustomProjectileEntity_onDamageOverrideBehaviors(List<ProjectileBehaviour> behaviours){
        if(this.lycanitesTweaks$projectileInfoOverride != null) {
            return this.lycanitesTweaks$projectileInfoOverride.behaviours;
        }
        return behaviours;
    }

    @Inject(
            method = "onDamage",
            at = @At("TAIL"),
            remap = false
    )
    private void lycanitesTweaks_lycanitesMobsCustomProjectileEntity_onDamageInstanceBehaviors(EntityLivingBase target, float damage, boolean attackSuccess, CallbackInfo ci){
        if(attackSuccess) {
            for(ProjectileBehaviour behaviour : this.lycanitesTweaks$instanceBehaviours) {
                behaviour.onProjectileDamage(this, this.getEntityWorld(), target, damage);
            }
        }
    }

    @ModifyExpressionValue(
            method = "onImpactComplete",
            at = @At(value = "FIELD", target = "Lcom/lycanitesmobs/core/info/projectile/ProjectileInfo;behaviours:Ljava/util/List;"),
            remap = false
    )
    private List<ProjectileBehaviour> lycanitesTweaks_lycanitesMobsCustomProjectileEntity_onImpactCompleteOverrideBehaviors(List<ProjectileBehaviour> behaviours){
        if(this.lycanitesTweaks$projectileInfoOverride != null) {
            return this.lycanitesTweaks$projectileInfoOverride.behaviours;
        }
        return behaviours;
    }

    @Inject(
            method = "onImpactComplete",
            at = @At("TAIL"),
            remap = false
    )
    private void lycanitesTweaks_lycanitesMobsCustomProjectileEntity_onImpactCompleteInstanceBehaviors(BlockPos impactPos, CallbackInfo ci){
        for(ProjectileBehaviour behaviour : this.lycanitesTweaks$instanceBehaviours) {
            behaviour.onProjectileImpact(this, this.getEntityWorld(), impactPos);
        }
    }

    @ModifyReturnValue(
            method = "isBurning",
            at = @At("RETURN")
    )
    private boolean lycanitesTweaks_lycanitesMobsCustomProjectileEntity_isBurningOverrideBehaviors(boolean isBurning){
        if(this.lycanitesTweaks$projectileInfoOverride != null)
            return this.lycanitesTweaks$projectileInfoOverride.burningEffect;

        return isBurning;
    }

    @Unique
    @Override
    public void lycanitesTweaks$addBehavior(ProjectileBehaviour behaviour) {
        this.lycanitesTweaks$instanceBehaviours.add(behaviour);
    }

    @Unique
    @Override
    public List<ProjectileBehaviour> lycanitesTweaks$getAllBehaviors() {
        return this.lycanitesTweaks$instanceBehaviours;
    }

    @Unique
    @Override
    public void lycanitesTweaks$applyProjectileInfoOverride(ProjectileInfo override) {
        this.lycanitesTweaks$projectileInfoOverride = override;
//        if(this.lycanitesTweaks$projectileInfoOverride == null) {
//            return;
//        }

        // It's all public so no fancy setter needed
//        // Stats:
//        this.projectileLife = this.lycanitesTweaks$projectileInfoOverride.lifetime;
//        this.setDamage(this.lycanitesTweaks$projectileInfoOverride.damage);
//        this.setPierce(this.lycanitesTweaks$projectileInfoOverride.pierce);
//        this.knockbackChance = this.lycanitesTweaks$projectileInfoOverride.knockbackChance;
//        this.weight = this.lycanitesTweaks$projectileInfoOverride.weight;
//
//        // Visual:
//        this.rollSpeed = this.lycanitesTweaks$projectileInfoOverride.rollSpeed;
//        if(this.rollSpeed > 0 && this.rand.nextBoolean()) {
//            this.rollSpeed = -this.rollSpeed;
//        }
//
//        // Flags:
//        this.waterProof = this.lycanitesTweaks$projectileInfoOverride.waterproof;
//        this.lavaProof = this.lycanitesTweaks$projectileInfoOverride.lavaproof;
//        this.cutsGrass = this.lycanitesTweaks$projectileInfoOverride.cutGrass;
//        this.ripper = this.lycanitesTweaks$projectileInfoOverride.ripper;
//        this.pierceBlocks = this.lycanitesTweaks$projectileInfoOverride.pierceBlocks;
//        this.animationFrameMax = this.lycanitesTweaks$projectileInfoOverride.animationFrames;
    }
}

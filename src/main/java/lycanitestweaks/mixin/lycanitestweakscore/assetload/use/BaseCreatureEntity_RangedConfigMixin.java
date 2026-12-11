package lycanitestweaks.mixin.lycanitestweakscore.assetload.use;

import com.lycanitesmobs.core.entity.BaseCreatureEntity;
import com.lycanitesmobs.core.entity.BaseProjectileEntity;
import com.lycanitesmobs.core.info.Subspecies;
import com.lycanitesmobs.core.info.Variant;
import com.lycanitesmobs.core.info.projectile.behaviours.ProjectileBehaviour;
import lycanitestweaks.util.IBaseCreatureEntity_VariantConfigMixin;
import lycanitestweaks.util.ICustomProjectileEntity_InstanceModificationMixin;
import lycanitestweaks.util.IIndexedVariant_AdditionalMixin;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLiving;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.World;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import java.util.List;

@Mixin(BaseCreatureEntity.class)
public abstract class BaseCreatureEntity_RangedConfigMixin extends EntityLiving implements IBaseCreatureEntity_VariantConfigMixin {

    @Shadow(remap = false) public Subspecies subspecies;
    @Shadow(remap = false) public Variant variant;

    @Unique
    private boolean lycanitesTweaks$useAttackRangedConfig = false;

    public BaseCreatureEntity_RangedConfigMixin(World worldIn) {
        super(worldIn);
    }

    @Inject(
            method = "fireProjectile(Lcom/lycanitesmobs/core/entity/BaseProjectileEntity;Lnet/minecraft/entity/Entity;FFLnet/minecraft/util/math/Vec3d;FFF)Lcom/lycanitesmobs/core/entity/BaseProjectileEntity;",
            at = @At(value = "INVOKE", target = "Lnet/minecraft/world/World;spawnEntity(Lnet/minecraft/entity/Entity;)Z")
    )
    private void lycanitesTweaks_lycanitesMobsBaseCreatureEntity_fireProjectileModifiableConfig(BaseProjectileEntity projectile, Entity target, float range, float angle, Vec3d offset, float velocity, float scale, float inaccuracy, CallbackInfoReturnable<BaseProjectileEntity> cir){
        List<ProjectileBehaviour> instanceBehaviors = null;
        if(this.lycanitesTweaks$useAttackRangedConfig) {
            this.lycanitesTweaks$useAttackRangedConfig = false;
            if(this.lycanitesTweaks$getVariantConfig() != null)
                instanceBehaviors = this.lycanitesTweaks$getVariantConfig().lycanitesTweaks$getProjectileBehaviours();
        }

        ICustomProjectileEntity_InstanceModificationMixin.initProjectileModifications(
                projectile,
                this.getEntityWorld(),
                target,
                instanceBehaviors
        );
    }

    @Unique
    @Override
    public IIndexedVariant_AdditionalMixin lycanitesTweaks$getVariantConfig() {
        if(this.variant instanceof IIndexedVariant_AdditionalMixin) {
            return (IIndexedVariant_AdditionalMixin) this.variant;
        }
        if(this.subspecies instanceof IIndexedVariant_AdditionalMixin) {
            return (IIndexedVariant_AdditionalMixin) this.subspecies;
        }
        return null;
    }

    @Unique
    @Override
    public void lycanitesTweaks$queueUseAttackRangedConfig() {
        this.lycanitesTweaks$useAttackRangedConfig = true;
    }
}

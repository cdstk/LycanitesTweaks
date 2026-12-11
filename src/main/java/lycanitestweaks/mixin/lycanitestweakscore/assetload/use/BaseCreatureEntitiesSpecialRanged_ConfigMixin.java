package lycanitestweaks.mixin.lycanitestweakscore.assetload.use;

import com.lycanitesmobs.core.entity.BaseCreatureEntity;
import com.lycanitesmobs.core.entity.BaseProjectileEntity;
import com.lycanitesmobs.core.entity.creature.EntityArchvile;
import com.lycanitesmobs.core.entity.creature.EntityCinder;
import com.lycanitesmobs.core.entity.creature.EntityEyewig;
import com.lycanitesmobs.core.entity.creature.EntityGorger;
import com.lycanitesmobs.core.entity.creature.EntityIgnibus;
import com.lycanitesmobs.core.entity.creature.EntityIoray;
import com.lycanitesmobs.core.entity.creature.EntitySerpix;
import com.lycanitesmobs.core.entity.creature.EntitySpriggan;
import com.lycanitesmobs.core.info.projectile.ProjectileInfo;
import com.lycanitesmobs.core.info.projectile.ProjectileManager;
import lycanitestweaks.util.IBaseCreatureEntity_VariantConfigMixin;
import lycanitestweaks.util.ICustomProjectileEntity_InstanceModificationMixin;
import lycanitestweaks.util.IIndexedVariant_AdditionalMixin;
import net.minecraft.entity.Entity;
import net.minecraft.world.World;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyArg;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(value = {
        EntityArchvile.class,
        EntityCinder.class,
        EntityEyewig.class,
        EntityGorger.class,
        EntityIgnibus.class,
        EntityIoray.class,
        EntitySerpix.class,
        EntitySpriggan.class
})
public abstract class BaseCreatureEntitiesSpecialRanged_ConfigMixin extends BaseCreatureEntity {

    @Unique
    private boolean lycanitesTweaks$fullOverride = false;
    @Unique
    private String lycanitesTweaks$simpleOverrideName = null;
    @Unique
    private String lycanitesTweaks$originalProjectileName = "";

    public BaseCreatureEntitiesSpecialRanged_ConfigMixin(World world) {
        super(world);
    }

    @ModifyArg(
            method = "attackRanged",
            at = @At(value = "INVOKE", target = "Lcom/lycanitesmobs/core/info/projectile/ProjectileManager;getProjectile(Ljava/lang/String;)Lcom/lycanitesmobs/core/info/projectile/ProjectileInfo;"),
            remap = false
    )
    private String lycanitesTweaks_lycanitesMobsBaseCreatureEntitiesSpecialRanged_attackRangedJsonOverrideSimple(String projectileName){
        if(this.lycanitesTweaks$fullOverride) return projectileName;
        if("".equals(this.lycanitesTweaks$simpleOverrideName)) return projectileName;
        if(this.lycanitesTweaks$simpleOverrideName != null) return this.lycanitesTweaks$simpleOverrideName;

        if(this instanceof IBaseCreatureEntity_VariantConfigMixin) {
            IIndexedVariant_AdditionalMixin variantConfig = ((IBaseCreatureEntity_VariantConfigMixin) this).lycanitesTweaks$getVariantConfig();
            this.lycanitesTweaks$simpleOverrideName = "";

            if(variantConfig != null) {
                ProjectileInfo projectileInfo = ProjectileManager.getInstance().getProjectile(projectileName);
                if(projectileInfo != null) {
                    this.lycanitesTweaks$fullOverride = variantConfig.lycanitesTweaks$createAttackRangedFullOverride(projectileInfo) != null;
                }

                if(this.lycanitesTweaks$fullOverride) {
                    this.lycanitesTweaks$originalProjectileName = projectileName;
                }
                else {
                    this.lycanitesTweaks$simpleOverrideName = variantConfig.lycanitesTweaks$getAttackRangedSimpleOverride();
                }
            }
        }

        if(this.lycanitesTweaks$simpleOverrideName != null)
            projectileName = this.lycanitesTweaks$simpleOverrideName;

        return projectileName;
    }

    @Inject(
            method = "attackRanged",
            at = @At(value = "INVOKE", target = "Lcom/lycanitesmobs/core/info/projectile/ProjectileManager;getProjectile(Ljava/lang/String;)Lcom/lycanitesmobs/core/info/projectile/ProjectileInfo;", shift = At.Shift.AFTER),
            cancellable = true,
            remap = false
    )
    private void lycanitesTweaks_lycanitesMobsBaseCreatureEntitiesSpecialRanged_attackRangedJsonOverrideFull(Entity target, float range, CallbackInfo ci){
        if(this.lycanitesTweaks$fullOverride) {
            if(this instanceof IBaseCreatureEntity_VariantConfigMixin) {
                IIndexedVariant_AdditionalMixin variantConfig = ((IBaseCreatureEntity_VariantConfigMixin) this).lycanitesTweaks$getVariantConfig();
                if(variantConfig != null) {
                    ProjectileInfo overrideInfo = variantConfig.lycanitesTweaks$getAttackRangedFullOverride(this.lycanitesTweaks$originalProjectileName);
                    if(overrideInfo != null) {
                        BaseProjectileEntity projectile = overrideInfo.createProjectile(this.getEntityWorld(), this);
                        ICustomProjectileEntity_InstanceModificationMixin.initProjectileModifications(
                                projectile,
                                this.getEntityWorld(),
                                target,
                                variantConfig.lycanitesTweaks$getProjectileBehaviours()
                        );
                        this.getEntityWorld().spawnEntity(projectile);
                        if(projectile.getLaunchSound() != null) {
                            this.playSound(projectile.getLaunchSound(), 1.0F, 1.0F / (this.getRNG().nextFloat() * 0.4F + 0.8F));
                        }
                        super.attackRanged(target, range);
                        ci.cancel();
                    }
                }
            }
        }
    }
}
